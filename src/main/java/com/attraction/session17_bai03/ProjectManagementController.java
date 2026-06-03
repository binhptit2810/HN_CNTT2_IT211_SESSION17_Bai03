package com.attraction.session17_bai03;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.RestController;
import java.util.UUID;

// Giả định TaskService là một Spring bean có tên 'taskService' và có các phương thức:
// boolean isTaskOwner(UUID taskId, String username)
// String getTaskCreator(UUID taskId)
// Để tránh sai luật tên file/public type, interface khai báo ở đây là package-private (không public).
interface TaskService {
    boolean isTaskOwner(UUID taskId, String username);
    String getTaskCreator(UUID taskId);
}

@RestController
@RequestMapping("/api")
public class ProjectManagementController {

    private final TaskService taskService;

    @Autowired
    public ProjectManagementController(TaskService taskService) {
        this.taskService = taskService;
    }

    @PostMapping("/projects")
    // Chỉ Product Owner (PO) được phép tạo dự án
    @PreAuthorize("hasRole('PO')")
    public String createProject() {
        return "Dự án mới đã được tạo bởi Product Owner.";
    }

    @PutMapping("/sprints/{id}")
    // Chỉ Scrum Master (SM) được phép quản lý sprint
    @PreAuthorize("hasRole('SM')")
    public String manageSprint(@PathVariable UUID id) {
        return "Sprint " + id + " đã được quản lý bởi Scrum Master.";
    }

    @PutMapping("/tasks/{taskId}/status")
    // Chỉ Developer (DEV) hoặc Tester (QA) mới có thể cập nhật trạng thái task của chính họ
    // Kiểm tra cả role và quyền sở hữu: phải là DEV hoặc QA, và phải là owner của task
    @PreAuthorize("hasAnyRole('DEV','QA') and @taskService.isTaskOwner(#taskId, authentication.name)")
    public String updateTaskStatus(@PathVariable UUID taskId) {
        // Logic cập nhật trạng thái task
        return "Trạng thái tác vụ " + taskId + " đã được cập nhật.";
    }

    @DeleteMapping("/tasks/{taskId}")
    // Chỉ người tạo task hoặc Product Owner (PO) mới được xóa task
    // @taskService.getTaskCreator(#taskId) có thể được dùng khi cần so sánh trực tiếp với authentication.name
    @PreAuthorize("hasRole('PO') or @taskService.isTaskOwner(#taskId, authentication.name)")
    public String deleteTask(@PathVariable UUID taskId) {
        return "Tác vụ " + taskId + " đã được xóa.";
    }

}


