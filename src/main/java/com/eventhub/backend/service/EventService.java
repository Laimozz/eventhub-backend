package com.eventhub.backend.service;

import com.eventhub.backend.dto.request.CreateEventRequest;
import com.eventhub.backend.dto.request.UpdateEventRequest;
import com.eventhub.backend.dto.response.EventResponse;
import com.eventhub.backend.dto.response.EventListResponse;
import com.eventhub.backend.dto.response.CategoryResponse;
import com.eventhub.backend.dto.response.PublicEventSummaryResponse;
import com.eventhub.backend.dto.response.PublicTicketTypeResponse;
import com.eventhub.backend.entity.Event;
import com.eventhub.backend.entity.EventGuest;
import com.eventhub.backend.entity.TicketType;
import com.eventhub.backend.entity.Venue;
import com.eventhub.backend.enums.EventStatus;
import com.eventhub.backend.enums.Role;
import com.eventhub.backend.enums.TicketSalesStatus;
import com.eventhub.backend.repository.CategoryRepository;
import com.eventhub.backend.repository.BookingItemRepository;
import com.eventhub.backend.repository.EventGuestRepository;
import com.eventhub.backend.repository.EventRepository;
import com.eventhub.backend.repository.TicketTypeRepository;
import com.eventhub.backend.repository.UserRepository;
import com.eventhub.backend.repository.VenueRepository;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.HashSet;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
@Slf4j
public class EventService {
    private final EventRepository events;
    private final VenueRepository venues;
    private final CategoryRepository categories;
    private final TicketTypeRepository ticketTypes;
    private final EventGuestRepository guests;
    private final NotificationService notifications;
    private final UserRepository users;
    private final Clock clock;
    private final EventImageService images;
    private final BookingItemRepository bookingItems;
    private final BookingService bookings;
    private final com.eventhub.backend.repository.TicketRepository issuedTickets;
    private final AiOutboxService aiOutbox;
    private final com.eventhub.backend.repository.RefundWorkflowRepository refundWorkflow;

    @Transactional(readOnly = true)
    public EventListResponse listEvents(Integer organizerId, int page, int size, String search, EventStatus status) {
        requireOrganizer(organizerId);
        if (page < 0 || size < 1 || size > 50 || search.length() > 255) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid pagination or search");
        }
        String pattern = "%" + search.strip().toLowerCase(java.util.Locale.ROOT)
                .replace("!", "!!").replace("%", "!%").replace("_", "!_") + "%";
        var result = events.findOrganizerEvents(organizerId, status, pattern,
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt", "id")));
        Map<EventStatus, Long> counts = new java.util.EnumMap<>(EventStatus.class);
        for (EventStatus item : EventStatus.values()) counts.put(item, 0L);
        events.countOrganizerStatuses(organizerId).forEach(item -> counts.put(item.getStatus(), item.getTotal()));
        var now = LocalDateTime.now(clock);
        return new EventListResponse(result.map(event -> EventListResponse.EventSummaryResponse.from(event, now))
                .getContent(), result.getNumber(), result.getSize(), result.getTotalElements(), result.getTotalPages(), counts);
    }

    @Transactional(readOnly = true)
    public EventResponse getEvent(Integer organizerId, Integer eventId) {
        requireOrganizer(organizerId);
        var event = events.findByIdAndOrganizerId(eventId, organizerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found"));
        return EventResponse.from(event, ticketTypes.findByEventIdOrderByIdAsc(eventId),
                guests.findByEventIdOrderByIdAsc(eventId), LocalDateTime.now(clock));
    }

    private com.eventhub.backend.entity.User requireOrganizer(Integer organizerId) {
        var organizer = users.findById(organizerId)
                .orElseThrow(() -> new AccessDeniedException("Organizer account is unavailable"));
        if (!organizer.isActive() || organizer.getRole() != Role.ORGANIZER) {
            throw new AccessDeniedException("Only active organizers can manage events");
        }
        return organizer;
    }

    private Event ownedForUpdate(Integer organizerId, Integer eventId) {
        requireOrganizer(organizerId);
        return events.findOwnedForUpdate(eventId, organizerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found"));
    }

    @Transactional
    public EventResponse cancelEvent(Integer organizerId, Integer eventId, String reason) {
        Event event = ownedForUpdate(organizerId, eventId);
        if (!EventResponse.canCancel(event, LocalDateTime.now(clock))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Event cannot be canceled in its current state");
        }
        event.setCancelReason(reason.strip());
        event.setStatus(EventStatus.CANCELED);
        event.setCanceledAt(LocalDateTime.now(clock));
        var savedTickets = ticketTypes.findForUpdate(eventId);
        savedTickets.forEach(ticket -> ticket.setStatus("INACTIVE"));
        bookings.cancelReservations(eventId);
        issuedTickets.invalidateUnusedForEvent(eventId);
        events.flush();
        refundWorkflow.seedEvent(eventId);
        aiOutbox.logEventOutbox(eventId, "CANCELED");
        notifyAdmin(event, "Sự kiện đã hủy", "EVENT_CANCELED", "\" đã được hủy.");
        String content = "Sự kiện #" + eventId + " đã được hủy. Lý do: " + event.getCancelReason()
                + ". Các khoản hoàn tiền đang chờ Admin kích hoạt theo sự kiện.";
        notifications.create(event.getOrganizer(), "Sự kiện đã hủy", content, "EVENT_CANCELED");
        notifications.notifyEventParticipants(eventId, "Sự kiện đã hủy", content, "EVENT_CANCELED");
        events.flush();
        return EventResponse.from(event, savedTickets, guests.findByEventIdOrderByIdAsc(eventId), LocalDateTime.now(clock));
    }

    @Transactional
    public EventResponse updateEvent(Integer organizerId, Integer eventId, UpdateEventRequest request,
            Map<String, MultipartFile> files) {
        Event event = ownedForUpdate(organizerId, eventId);
        if (!EventResponse.canEdit(event, LocalDateTime.now(clock))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Only upcoming pending, approved or rejected events can be edited");
        }
        validateScheduleAndCapacity(request.toCreateRequest());
        var category = categories.findById(request.categoryId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Category not found"));
        var currentTickets = ticketTypes.findForUpdate(eventId);
        var currentGuests = guests.findByEventIdOrderByIdAsc(eventId);
        Map<Integer, TicketType> ticketById = new LinkedHashMap<>();
        currentTickets.forEach(ticket -> ticketById.put(ticket.getId(), ticket));
        Map<Integer, EventGuest> guestById = new LinkedHashMap<>();
        currentGuests.forEach(guest -> guestById.put(guest.getId(), guest));
        Set<Integer> keptTickets = new HashSet<>();
        Set<Integer> keptGuests = new HashSet<>();
        for (var input : request.ticketTypes()) {
            if (input.id() != null) {
                if (!ticketById.containsKey(input.id()) || !keptTickets.add(input.id())) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid or duplicate ticket type ID");
                }
                var ticket = ticketById.get(input.id());
                int allocated = ticket.getQuantity() - ticket.getRemainingQuantity();
                if (input.quantity() < allocated) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Ticket quantity is below sold and reserved quantity");
                }
            }
        }
        var removedTickets = currentTickets.stream().filter(ticket -> !keptTickets.contains(ticket.getId())).toList();
        for (var ticket : removedTickets) {
            if (ticket.getReservedQuantity() > 0 || !ticket.getQuantity().equals(ticket.getRemainingQuantity())
                    || bookingItems.existsByTicketTypeId(ticket.getId())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Cannot delete a ticket type with bookings or reservations");
            }
        }
        var guestInputs = request.guests() == null ? List.<UpdateEventRequest.GuestRequest>of() : request.guests();
        for (var input : guestInputs) {
            if (input.id() != null && (!guestById.containsKey(input.id()) || !keptGuests.add(input.id()))) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid or duplicate guest ID");
            }
        }
        Set<String> required = new HashSet<>();
        Set<String> allowed = new HashSet<>(Set.of("bannerImage", "thumbnailImage", "imageZone"));
        for (int index = 0; index < request.ticketTypes().size(); index++) {
            allowed.add("ticketImage" + index);
            if (request.ticketTypes().get(index).id() == null) required.add("ticketImage" + index);
        }
        for (int index = 0; index < guestInputs.size(); index++) {
            allowed.add("guestImage" + index);
            if (Boolean.TRUE.equals(guestInputs.get(index).removeImage()) && files.containsKey("guestImage" + index)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot replace and remove the same guest image");
            }
        }
        if (Boolean.TRUE.equals(request.removeImageZone()) && files.containsKey("imageZone")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot replace and remove the same zone image");
        }
        var prepared = prepareImages(required, allowed, files);

        // Venues may be shared: editing this event must not modify another event's location.
        Venue venue = event.getVenue();
        if (events.countByVenueId(venue.getId()) > 1) venue = new Venue();
        venue.setCity(request.venue().city().strip());
        venue.setAddress(request.venue().address().strip());
        venue.setCapacity(request.venue().capacity());
        event.setVenue(venues.save(venue));
        event.setCategory(category);
        event.setName(request.name().strip());
        event.setDescription(request.description());
        event.setStartTime(request.startTime());
        event.setEndTime(request.endTime());
        event.setStatus(EventStatus.PENDING_APPROVAL);
        event.setReviewedBy(null);
        event.setReviewedAt(null);
        event.setRejectReason(null);
        if (Boolean.TRUE.equals(request.removeImageZone())) event.setImageZoneUrl(null);
        ticketTypes.deleteAll(removedTickets);
        List<TicketType> savedTickets = new ArrayList<>();
        for (var input : request.ticketTypes()) {
            var ticket = input.id() == null ? new TicketType() : ticketById.get(input.id());
            int allocated = input.id() == null ? 0 : ticket.getQuantity() - ticket.getRemainingQuantity();
            ticket.setEvent(event);
            ticket.setName(input.name().strip());
            ticket.setDescription(input.description());
            ticket.setPrice(input.price());
            ticket.setQuantity(input.quantity());
            ticket.setRemainingQuantity(input.quantity() - allocated);
            ticket.setSaleStartTime(input.saleStartTime());
            ticket.setSaleEndTime(input.saleEndTime());
            ticket.setStatus("INACTIVE");
            if (input.id() == null) ticket.setImageUrl("");
            savedTickets.add(ticket);
        }
        ticketTypes.saveAll(savedTickets);
        guests.deleteAll(currentGuests.stream().filter(guest -> !keptGuests.contains(guest.getId())).toList());
        List<EventGuest> savedGuests = new ArrayList<>();
        for (var input : guestInputs) {
            var guest = input.id() == null ? new EventGuest() : guestById.get(input.id());
            guest.setEvent(event);
            guest.setName(input.name().strip());
            guest.setRole(input.role().strip());
            guest.setDescription(input.description());
            if (Boolean.TRUE.equals(input.removeImage())) guest.setImageUrl(null);
            savedGuests.add(guest);
        }
        guests.saveAll(savedGuests);
        notifyAdmin(event, "Có sự kiện cập nhật chờ duyệt", "EVENT_PENDING_APPROVAL",
                "\" vừa được cập nhật và gửi lên chờ duyệt.");
        notifications.create(event.getOrganizer(), "Cập nhật sự kiện thành công",
                "Sự kiện #" + eventId + " đã được cập nhật thành công và đang chờ xét duyệt lại.", "EVENT_UPDATED");
        notifications.notifyEventParticipants(eventId, "Thông tin sự kiện được cập nhật",
                "Sự kiện #" + eventId + " vừa được cập nhật và đang chờ xét duyệt lại.", "EVENT_UPDATED");
        events.flush();
        aiOutbox.logEventOutbox(eventId, "UPDATE");
        var urls = uploadImages(prepared);
        if (urls.containsKey("bannerImage")) event.setBannerImageUrl(urls.get("bannerImage"));
        if (urls.containsKey("thumbnailImage")) event.setThumbnailImageUrl(urls.get("thumbnailImage"));
        if (urls.containsKey("imageZone")) event.setImageZoneUrl(urls.get("imageZone"));
        for (int index = 0; index < savedTickets.size(); index++) {
            if (urls.containsKey("ticketImage" + index)) savedTickets.get(index).setImageUrl(urls.get("ticketImage" + index));
        }
        for (int index = 0; index < savedGuests.size(); index++) {
            if (urls.containsKey("guestImage" + index)) savedGuests.get(index).setImageUrl(urls.get("guestImage" + index));
        }
        events.flush();
        return EventResponse.from(event, savedTickets, savedGuests, LocalDateTime.now(clock));
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> getCategories() {
        return categories.findAll(Sort.by("name")).stream()
                .map(category -> new CategoryResponse(category.getId(), category.getName(), category.getDescription()))
                .toList();
    }

    @Transactional
    public EventResponse createEvent(Integer organizerId, CreateEventRequest request, Map<String, MultipartFile> files) {
        var organizer = requireOrganizer(organizerId);
        validateScheduleAndCapacity(request);
        var category = categories.findById(request.categoryId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Category not found"));
        var prepared = prepareImages(request, files);

        Venue venue = new Venue();
        venue.setCity(request.venue().city().strip());
        venue.setAddress(request.venue().address().strip());
        venue.setCapacity(request.venue().capacity());
        venues.save(venue);

        Event event = new Event();
        event.setOrganizer(organizer);
        event.setVenue(venue);
        event.setCategory(category);
        event.setName(request.name().strip());
        event.setDescription(request.description());
        // These empty values exist only inside this transaction, until Cloudinary returns URLs.
        event.setThumbnailImageUrl("");
        event.setBannerImageUrl("");
        event.setStartTime(request.startTime());
        event.setEndTime(request.endTime());
        event.setStatus(EventStatus.PENDING_APPROVAL);
        events.save(event);

        List<TicketType> savedTicketTypes = ticketTypes.saveAll(request.ticketTypes().stream().map(input -> {
            TicketType ticketType = new TicketType();
            ticketType.setEvent(event);
            ticketType.setName(input.name().strip());
            ticketType.setDescription(input.description());
            ticketType.setImageUrl("");
            ticketType.setPrice(input.price());
            ticketType.setQuantity(input.quantity());
            ticketType.setReservedQuantity(0);
            ticketType.setRemainingQuantity(input.quantity());
            ticketType.setSaleStartTime(input.saleStartTime());
            ticketType.setSaleEndTime(input.saleEndTime());
            // Ticket sales remain inactive while the event awaits approval.
            ticketType.setStatus("INACTIVE");
            return ticketType;
        }).toList());

        List<EventGuest> savedGuests = request.guests() == null ? List.of()
                : guests.saveAll(request.guests().stream().map(input -> {
                    EventGuest guest = new EventGuest();
                    guest.setEvent(event);
                    guest.setName(input.name().strip());
                    guest.setRole(input.role().strip());
                    guest.setDescription(input.description());
                    return guest;
                }).toList());
        notifyAdmin(event);
        notifications.create(organizer, "Tạo sự kiện thành công",
                "Sự kiện \"" + event.getName() + "\" đã được tạo thành công và đang chờ xét duyệt.", "EVENT_CREATED");
        // Fail on DB constraints before starting any external uploads.
        events.flush();
        aiOutbox.logEventOutbox(event.getId(), "INSERT");
        Map<String, String> urls = uploadImages(prepared);
        event.setBannerImageUrl(urls.get("bannerImage"));
        event.setThumbnailImageUrl(urls.get("thumbnailImage"));
        event.setImageZoneUrl(urls.get("imageZone"));
        for (int index = 0; index < savedTicketTypes.size(); index++) {
            savedTicketTypes.get(index).setImageUrl(urls.get("ticketImage" + index));
        }
        for (int index = 0; index < savedGuests.size(); index++) {
            savedGuests.get(index).setImageUrl(urls.get("guestImage" + index));
        }
        events.flush();
        return EventResponse.from(event, savedTicketTypes, savedGuests, LocalDateTime.now(clock));
    }

    private Map<String, EventImageService.PreparedImage> prepareImages(CreateEventRequest request,
            Map<String, MultipartFile> files) {
        Set<String> required = new HashSet<>(Set.of("bannerImage", "thumbnailImage"));
        Set<String> allowed = new HashSet<>(required);
        allowed.add("imageZone");
        for (int index = 0; index < request.ticketTypes().size(); index++) {
            required.add("ticketImage" + index);
            allowed.add("ticketImage" + index);
        }
        if (request.guests() != null) {
            for (int index = 0; index < request.guests().size(); index++) allowed.add("guestImage" + index);
        }
        return prepareImages(required, allowed, files);
    }

    private Map<String, EventImageService.PreparedImage> prepareImages(Set<String> required, Set<String> allowed,
            Map<String, MultipartFile> files) {
        if (!files.keySet().containsAll(required) || !allowed.containsAll(files.keySet())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Missing required images or unexpected image fields");
        }
        var prepared = new LinkedHashMap<String, EventImageService.PreparedImage>();
        // Validate every image before writing data or contacting Cloudinary.
        files.forEach((name, file) -> prepared.put(name, images.prepare(file)));
        return prepared;
    }

    private Map<String, String> uploadImages(Map<String, EventImageService.PreparedImage> prepared) {
        if (prepared.isEmpty()) return Map.of();
        images.verifyConfiguration();
        List<String> attemptedImageIds = new ArrayList<>();
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                if (status != STATUS_COMMITTED) {
                    for (String id : attemptedImageIds) {
                        try {
                            images.delete(id);
                        } catch (RuntimeException exception) {
                            // Keep the original creation failure; make cleanup failures visible without credentials.
                            log.error("Could not clean up Cloudinary image after event rollback: {}", id);
                        }
                    }
                }
            }
        });
        Map<String, String> urls = new LinkedHashMap<>();
        prepared.forEach((name, image) -> {
            String id = UUID.randomUUID().toString();
            // Track before upload so a timeout after Cloudinary accepts the file is also compensated.
            attemptedImageIds.add(id);
            urls.put(name, images.upload(image, id));
        });
        return urls;
    }

    private void notifyAdmin(Event event) {
        notifyAdmin(event, "Có sự kiện mới chờ duyệt", "EVENT_PENDING_APPROVAL", "\" vừa được gửi lên chờ duyệt.");
    }

    private void notifyAdmin(Event event, String title, String type, String suffix) {
        users.findByRoleAndStatus(Role.ADMIN, "ACTIVE").forEach(admin -> {
            String prefix = "Sự kiện \"";
            String eventName = event.getName();
            int maxNameLength = 255 - prefix.length() - suffix.length();
            // Keep the message within the existing VARCHAR(255), including long event names.
            if (eventName.codePointCount(0, eventName.length()) > maxNameLength) {
                eventName = eventName.substring(0, eventName.offsetByCodePoints(0, maxNameLength - 3)) + "...";
            }
            notifications.create(admin, title, prefix + eventName + suffix, type);
        });
    }

    private void validateScheduleAndCapacity(CreateEventRequest request) {
        if (!request.startTime().isAfter(LocalDateTime.now(clock))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Event start time must be in the future (UTC)");
        }
        if (!request.endTime().isAfter(request.startTime())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Event end time must be after start time");
        }
        long totalQuantity = 0;
        for (var ticketType : request.ticketTypes()) {
            if (ticketType.saleEndTime().isBefore(ticketType.saleStartTime())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Ticket sale end time must not be before sale start time");
            }
            if (!ticketType.saleStartTime().isBefore(request.startTime())
                    || !ticketType.saleEndTime().isBefore(request.startTime())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Ticket sales must start and end before the event starts");
            }
            totalQuantity += ticketType.quantity();
        }
        if (totalQuantity > request.venue().capacity()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Total ticket quantity exceeds venue capacity");
        }
    }

    @Transactional(readOnly = true)
    public com.eventhub.backend.dto.response.PublicEventListResponse listPublicEvents(
            Integer categoryId, String city, LocalDateTime fromDate, LocalDateTime toDate, String search, int page, int size) {
        return listPublicEvents(categoryId, city, fromDate, toDate, search, page, size, "newest");
    }

    @Transactional(readOnly = true)
    public com.eventhub.backend.dto.response.PublicEventListResponse listPublicEvents(
            Integer categoryId, String city, LocalDateTime fromDate, LocalDateTime toDate, String search, int page, int size, String sort) {
        if (page < 0 || size < 1 || size > 50 || (search != null && search.length() > 255)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid pagination or search");
        }
        String pattern = search == null ? "%%" : "%" + search.strip().toLowerCase(java.util.Locale.ROOT)
                .replace("!", "!!").replace("%", "!%").replace("_", "!_") + "%";
        String lowerCity = (city == null || city.isBlank()) ? null : city.trim().toLowerCase(java.util.Locale.ROOT);
        var now = LocalDateTime.now(clock);
        List<EventStatus> statuses = List.of(EventStatus.APPROVED, EventStatus.ONGOING);
        boolean isOldest = "oldest".equalsIgnoreCase(sort) || "asc".equalsIgnoreCase(sort);
        Sort.Direction direction = isOldest ? Sort.Direction.ASC : Sort.Direction.DESC;
        var pagedResult = events.findPublicEvents(categoryId, lowerCity, fromDate, toDate, pattern, statuses, now,
                PageRequest.of(page, size, Sort.by(direction, "startTime").and(Sort.by(direction, "id"))));
        var byEvent = publicTicketTypes(pagedResult.getContent());
        return new com.eventhub.backend.dto.response.PublicEventListResponse(
                pagedResult.getContent().stream().map(event -> publicSummary(event, byEvent.getOrDefault(event.getId(), List.of()), now)).toList(),
                pagedResult.getNumber(),
                pagedResult.getSize(),
                pagedResult.getTotalElements(),
                pagedResult.getTotalPages()
        );
    }

    @Transactional(readOnly = true)
    public com.eventhub.backend.dto.response.PublicEventDetailResponse getPublicEvent(Integer eventId) {
        Event event = events.findById(eventId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found"));
                
        if (event.getStatus() != EventStatus.APPROVED && event.getStatus() != EventStatus.ONGOING && event.getStatus() != EventStatus.COMPLETED) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not available");
        }

        var now = LocalDateTime.now(clock);
        List<EventStatus> statuses = List.of(EventStatus.APPROVED, EventStatus.ONGOING);
        var suggestions = events.findSuggestedEvents(eventId, statuses, now, PageRequest.of(0, 10));
        var byEvent = publicTicketTypes(suggestions);
        var suggested = suggestions.stream()
                .map(item -> publicSummary(item, byEvent.getOrDefault(item.getId(), List.of()), now)).toList();
        var types = ticketTypes.findByEventIdOrderByIdAsc(eventId);
        java.math.BigDecimal minPrice = types.stream()
                .map(TicketType::getPrice)
                .min(java.util.Comparator.naturalOrder())
                .orElse(null);

        return new com.eventhub.backend.dto.response.PublicEventDetailResponse(
                event.getId(),
                event.getName(),
                event.getDescription(),
                event.getThumbnailImageUrl(),
                event.getBannerImageUrl(),
                event.getImageZoneUrl(),
                event.getStartTime(),
                event.getEndTime(),
                event.getOrganizer().getFullName() != null ? event.getOrganizer().getFullName() : event.getOrganizer().getEmail(),
                event.getCategory().getName(),
                new com.eventhub.backend.dto.response.PublicEventDetailResponse.Venue(event.getVenue().getCity(), event.getVenue().getAddress()),
                minPrice,
                suggested,
                EventLifecycleService.statusAt(event, now),
                salesStatus(event, types, now),
                types.stream().map(type -> new PublicTicketTypeResponse(type.getId(), type.getName(), type.getDescription(),
                        type.getPrice(), type.getRemainingQuantity(), type.getSaleStartTime(), type.getSaleEndTime(),
                        ticketSalesStatus(event, type, now))).toList()
        );
    }

    private Map<Integer, List<TicketType>> publicTicketTypes(List<Event> publicEvents) {
        if (publicEvents.isEmpty()) return Map.of();
        return ticketTypes.findByEventIds(publicEvents.stream().map(Event::getId).toList()).stream()
                .collect(java.util.stream.Collectors.groupingBy(type -> type.getEvent().getId()));
    }

    private PublicEventSummaryResponse publicSummary(Event event, List<TicketType> types, LocalDateTime now) {
        var price = types.stream().map(TicketType::getPrice).min(java.util.Comparator.naturalOrder()).orElse(null);
        return new PublicEventSummaryResponse(event.getId(), event.getName(), event.getThumbnailImageUrl(),
                event.getStartTime(), event.getEndTime(), event.getVenue().getCity(), price,
                EventLifecycleService.statusAt(event, now), salesStatus(event, types, now));
    }

    private TicketSalesStatus ticketSalesStatus(Event event, TicketType type, LocalDateTime now) {
        if (!now.isBefore(event.getStartTime())) return TicketSalesStatus.SALES_ENDED;
        if (event.getStatus() != EventStatus.APPROVED || !"ACTIVE".equals(type.getStatus())) return TicketSalesStatus.UNAVAILABLE;
        if (now.isBefore(type.getSaleStartTime())) return TicketSalesStatus.NOT_ON_SALE;
        if (!now.isBefore(type.getSaleEndTime())) return TicketSalesStatus.SALES_ENDED;
        return type.getRemainingQuantity() > 0 ? TicketSalesStatus.ON_SALE : TicketSalesStatus.SOLD_OUT;
    }

    private TicketSalesStatus salesStatus(Event event, List<TicketType> types, LocalDateTime now) {
        if (!now.isBefore(event.getStartTime())) return TicketSalesStatus.SALES_ENDED;
        var states = types.stream().map(type -> ticketSalesStatus(event, type, now)).toList();
        for (var state : List.of(TicketSalesStatus.ON_SALE, TicketSalesStatus.SOLD_OUT, TicketSalesStatus.NOT_ON_SALE,
                TicketSalesStatus.SALES_ENDED)) {
            if (states.contains(state)) return state;
        }
        return TicketSalesStatus.UNAVAILABLE;
    }
}
