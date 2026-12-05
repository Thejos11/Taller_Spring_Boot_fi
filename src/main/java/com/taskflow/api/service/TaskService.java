package com.taskflow.api.service;

import com.taskflow.api.dto.TaskRequestDTO;
import com.taskflow.api.dto.TaskResponseDTO;
import com.taskflow.api.model.Task;
import com.taskflow.api.repository.TaskRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class TaskService {

    private final TaskRepository taskRepository;

    @Value("${taskflow.max-tasks:50}")
    private int maxTasks;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @Transactional(readOnly = true)
    public List<TaskResponseDTO> getAllTasks(Boolean completed, String search) {
        List<Task> tasks;
        if (completed != null) {
            tasks = taskRepository.findByCompleted(completed);
        } else if (search != null && !search.isBlank()) {
            tasks = taskRepository.findByTitleContainingIgnoreCase(search);
        } else {
            tasks = taskRepository.findAll();
        }
        return tasks.stream()
                .map(TaskResponseDTO::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public Optional<TaskResponseDTO> getTaskById(Long id) {
        return taskRepository.findById(id)
                .map(TaskResponseDTO::fromEntity);
    }

    @Transactional
    public TaskResponseDTO createTask(TaskRequestDTO requestDTO) {
        if (taskRepository.count() >= maxTasks) {
            throw new IllegalStateException("Se ha alcanzado el límite de tareas en el sistema");
        }
        Task task = new Task(requestDTO.title(), requestDTO.description());
        Task savedTask = taskRepository.save(task);
        return TaskResponseDTO.fromEntity(savedTask);
    }

    @Transactional
    public Optional<TaskResponseDTO> updateTask(Long id, TaskRequestDTO requestDTO) {
        return taskRepository.findById(id).map(existingTask -> {
            existingTask.setTitle(requestDTO.title());
            existingTask.setDescription(requestDTO.description());
            Task updatedTask = taskRepository.save(existingTask);
            return TaskResponseDTO.fromEntity(updatedTask);
        });
    }

    @Transactional
    public Optional<TaskResponseDTO> markAsCompleted(Long id) {
        return taskRepository.findById(id).map(task -> {
            task.setCompleted(true);
            Task updated = taskRepository.save(task);
            return TaskResponseDTO.fromEntity(updated);
        });
    }

    @Transactional
    public boolean deleteTask(Long id) {
        if (taskRepository.existsById(id)) {
            taskRepository.deleteById(id);
            return true;
        }
        return false;
    }
}