package gr.hua.dit.project.mycitygov.core.service.mapper;

import gr.hua.dit.project.mycitygov.core.model.Appointment;
import gr.hua.dit.project.mycitygov.core.service.model.AppointmentView;
import gr.hua.dit.project.mycitygov.core.service.model.ServiceDepartmentView;
import org.springframework.stereotype.Component;

/**
 * Mapper to convert {@link Appointment} to {@link AppointmentView}.
 */
@Component
public class AppointmentMapper {

    private final UserMapper userMapper;

    public AppointmentMapper(final UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    public AppointmentView convertAppointmentToAppointmentView(final Appointment appointment) {
        if (appointment == null) {
            return null;
        }

        // Placeholder for Department mapping
        final ServiceDepartmentView departmentView = new ServiceDepartmentView(
                appointment.getDepartment().getId(),
                appointment.getDepartment().getName(),
                appointment.getDepartment().getDescription()
        );

        return new AppointmentView(
                appointment.getId(),
                this.userMapper.convertUserToUserView(appointment.getUser()),
                this.userMapper.convertUserToUserView(appointment.getAssignedEmployee()),
                departmentView,
                appointment.getAppointmentTime(),
                appointment.isConfirmed(),
                appointment.isCancelled(),
                appointment.getReason()
        );
    }
}