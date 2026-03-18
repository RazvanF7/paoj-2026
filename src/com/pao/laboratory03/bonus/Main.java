package com.pao.laboratory03.bonus;

import com.pao.laboratory03.bonus.exception.InvalidTransitionException;
import com.pao.laboratory03.bonus.exception.TaskNotFoundException;
import com.pao.laboratory03.bonus.model.Priority;
import com.pao.laboratory03.bonus.model.Status;
import com.pao.laboratory03.bonus.model.Task;
import com.pao.laboratory03.bonus.service.TaskService;

import java.util.List;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        TaskService service = TaskService.getInstance();

        // 5 taskuri
        System.out.println("Adaugare taskuri");
        Task t1 = service.addTask("Fix login bug", Priority.CRITICAL);
        System.out.println("Adaugat: " + t1);
        Task t2 = service.addTask("Add dark mode", Priority.LOW);
        System.out.println("Adaugat: " + t2);
        Task t3 = service.addTask("Update docs", Priority.MEDIUM);
        System.out.println("Adaugat: " + t3);
        Task t4 = service.addTask("Fix memory leak", Priority.HIGH);
        System.out.println("Adaugat: " + t4);
        Task t5 = service.addTask("Refactor DB layer", Priority.HIGH);
        System.out.println("Adaugat: " + t5);

        // 3 taskuri asignate
        System.out.println("\nAsignare ");
        service.assignTask("T001", "Ana");
        System.out.println("T001 -> Ana");
        service.assignTask("T003", "Mihai");
        System.out.println("T003 -> Mihai");
        service.assignTask("T004", "Elena");
        System.out.println("T004 -> Elena");

        // schimbare status
        System.out.println("\nSchimbare status");
        service.changeStatus("T001", Status.IN_PROGRESS);
        System.out.println("T001: TODO -> IN_PROGRESS");
        service.changeStatus("T001", Status.DONE);
        System.out.println("T001: IN_PROGRESS -> DONE");
        service.changeStatus("T003", Status.IN_PROGRESS);
        System.out.println("T003: TODO -> IN_PROGRESS");

        try {
            service.changeStatus("T001", Status.TODO);
        } catch (InvalidTransitionException e) {
            System.out.println("T001: DONE -> TODO -> InvalidTransitionException: " + e.getMessage());
        }

        // taskuri HIGH
        System.out.println("\nTask-uri HIGH");
        List<Task> highTasks = service.getTasksByPriority(Priority.HIGH);
        for (Task t : highTasks) {
            System.out.println(t);
        }

        // sumar status
        System.out.println("\nSumar status");
        Map<Status, Long> summary = service.getStatusSummary();
        for (Map.Entry<Status, Long> entry : summary.entrySet()) {
            System.out.println(entry.getKey() + ": " + entry.getValue());
        }

        // taskuri neasignate
        System.out.println("\nTask-uri neasignate");
        List<Task> unassigned = service.getUnassignedTasks();
        for (Task t : unassigned) {
            System.out.println(t.getId() + ": " + t.getTitle());
        }

        // scor urgenta total
        System.out.println("\nScor urgenta total");
        double score = service.getTotalUrgencyScore(5);
        System.out.println("Total: " + score);

        // audit log
        System.out.println("\nAudit log");
        service.printAuditLog();

        // exceptii
        System.out.println("\nExceptii");
        try {
            service.assignTask("T999", "Nimeni");
        } catch (TaskNotFoundException e) {
            System.out.println("TaskNotFoundException: " + e.getMessage());
        }
    }
}
