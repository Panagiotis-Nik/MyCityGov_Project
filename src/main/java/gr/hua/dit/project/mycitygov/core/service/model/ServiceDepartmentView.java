package gr.hua.dit.project.mycitygov.core.service.model;

/**
 * General view of a ServiceDepartment entity.
 */
public record ServiceDepartmentView(
        long id,
        String name,
        String description
) {}