package aston.lab.employeeserver.util;

import java.util.UUID;

public final class EmployeeApiPaths {

    public static final String BASE_PATH = "/api/v1/employees";

    private static final String PHOTO_PATH_TEMPLATE = BASE_PATH + "/%s/photo";

    public static String buildPhotoUrl(UUID employeeId) {
        return String.format(PHOTO_PATH_TEMPLATE, employeeId);
    }

    private EmployeeApiPaths() {}

}
