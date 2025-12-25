package aston.lab.currentaccount.integration.employee.service;

import aston.lab.currentaccount.integration.employee.dto.EmployeeDivisionCodeDto;

import java.util.UUID;

public interface EmployeeService {

    /**
     * <p>Получить код подразделения банка по ID сотрудника</p>
     *
     * @param employeeId уникальный идентификатор сотрудника
     * @return String код подразделения (0001, 0154 и т.д.)
     *
     * <p><b>Коды ответов:</b></p>
     * <ul>
     *     <li><b>200</b> — успешно</li>
     *     <li><b>404</b> — сотрудник не найден</li>
     *     <li><b>500</b> — внутренняя ошибка сервера</li>
     * </ul>
     */
    EmployeeDivisionCodeDto getEmployeeDivisionCode(UUID employeeId);
}