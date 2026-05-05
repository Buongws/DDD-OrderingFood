package com.foodordering.notification.api;

import com.foodordering.notification.api.dto.MarkAllNotificationsReadResponse;
import com.foodordering.notification.api.dto.NotificationResponse;
import com.foodordering.notification.api.mapper.NotificationApiMapper;
import com.foodordering.notification.application.NotificationService;
import com.foodordering.shared.api.ApiResponse;
import com.foodordering.shared.api.PageResponse;
import com.foodordering.shared.constants.ApiPaths;
import com.foodordering.shared.util.PageableFactory;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.security.Principal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.NOTIFICATIONS)
@Tag(name = "Notifications")
public class NotificationController {

    private final NotificationService notificationService;
    private final NotificationApiMapper mapper;

    public NotificationController(NotificationService notificationService, NotificationApiMapper mapper) {
        this.notificationService = notificationService;
        this.mapper = mapper;
    }

    @GetMapping
    @Operation(summary = "List the current user's notifications")
    public ApiResponse<PageResponse<NotificationResponse>> list(
            Principal principal,
            @RequestParam(defaultValue = "" + PageableFactory.DEFAULT_PAGE) int page,
            @RequestParam(defaultValue = "" + PageableFactory.DEFAULT_SIZE) int size
    ) {
        return ApiResponse.success(
                "Notifications",
                PageResponse.from(notificationService.listCurrentUserNotifications(principal.getName(), page, size)
                        .map(mapper::toResponse))
        );
    }

    @PatchMapping("/{notificationId}/read")
    @Operation(summary = "Mark one notification as read")
    public ApiResponse<NotificationResponse> markRead(
            Principal principal,
            @PathVariable Long notificationId
    ) {
        return ApiResponse.success(
                "Notification marked as read",
                mapper.toResponse(notificationService.markRead(principal.getName(), notificationId))
        );
    }

    @PatchMapping("/read-all")
    @Operation(summary = "Mark all current user's notifications as read")
    public ApiResponse<MarkAllNotificationsReadResponse> markAllRead(Principal principal) {
        return ApiResponse.success(
                "Notifications marked as read",
                new MarkAllNotificationsReadResponse(notificationService.markAllRead(principal.getName()))
        );
    }
}
