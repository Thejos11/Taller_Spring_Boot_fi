package com.taskflow.api.model;

/**
 * Roles disponibles en TaskFlow.
 * Se almacenan en la base de datos como texto y Spring Security los expone
 * como ROLE_USER y ROLE_ADMIN.
 */
public enum Role {
    USER,
    ADMIN
}
