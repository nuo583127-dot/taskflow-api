package com.chennuo.taskflow.init;

import com.chennuo.taskflow.entity.Task;
import com.chennuo.taskflow.entity.TaskPriority;
import com.chennuo.taskflow.entity.TaskStatus;
import com.chennuo.taskflow.entity.AppUser;
import com.chennuo.taskflow.repository.AppUserRepository;
import com.chennuo.taskflow.repository.TaskRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;

@Configuration
public class DemoDataInitializer {

    @Bean
    CommandLineRunner initData(
            AppUserRepository appUserRepository,
            TaskRepository taskRepository,
            PasswordEncoder passwordEncoder
    ) {
        return args -> {
            AppUser demoUser = appUserRepository.findByUsernameIgnoreCase("demo").orElse(null);
            if (demoUser == null) {
                demoUser = new AppUser();
                demoUser.setUsername("demo");
                demoUser.setPasswordHash(passwordEncoder.encode("demo123"));
                demoUser.setDisplayName("演示用户");
                demoUser = appUserRepository.save(demoUser);
            }

            if (taskRepository.countByOwnerId(demoUser.getId()) == 0) {
                taskRepository.save(createTask(demoUser, "学习 Spring Boot", "完成 Controller、Service、Repository 分层", TaskStatus.TODO, TaskPriority.HIGH, LocalDate.now().plusDays(7)));
                taskRepository.save(createTask(demoUser, "练习 MySQL", "熟悉表设计、索引、分页查询", TaskStatus.IN_PROGRESS, TaskPriority.MEDIUM, LocalDate.now().plusDays(5)));
                taskRepository.save(createTask(demoUser, "整理简历项目描述", "把项目亮点写成面试可讲的故事", TaskStatus.DONE, TaskPriority.LOW, LocalDate.now().plusDays(1)));
            }
        };
    }

    private Task createTask(
            AppUser owner,
            String title,
            String description,
            TaskStatus status,
            TaskPriority priority,
            LocalDate dueDate
    ) {
        Task task = new Task();
        task.setOwner(owner);
        task.setTitle(title);
        task.setDescription(description);
        task.setStatus(status);
        task.setPriority(priority);
        task.setDueDate(dueDate);
        return task;
    }
}
