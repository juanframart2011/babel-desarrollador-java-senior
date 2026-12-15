package com.babel.employee.repository;

import com.babel.employee.entity.Employee;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Data access for {@link Employee}.
 */
@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    /**
     * Case- and accent-insensitive partial search on every name component and on the full name.
     *
     * @param name text to look for
     * @return matching employees ordered by id
     */
    @Query("""
            SELECT e FROM Employee e WHERE
                REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(LOWER(e.firstName), 'á', 'a'), 'é', 'e'),
                    'í', 'i'), 'ó', 'o'), 'ú', 'u')
                    LIKE CONCAT('%', REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(LOWER(:name), 'á', 'a'),
                    'é', 'e'), 'í', 'i'), 'ó', 'o'), 'ú', 'u'), '%')
                OR REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(LOWER(COALESCE(e.middleName, '')), 'á', 'a'),
                    'é', 'e'), 'í', 'i'), 'ó', 'o'), 'ú', 'u')
                    LIKE CONCAT('%', REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(LOWER(:name), 'á', 'a'),
                    'é', 'e'), 'í', 'i'), 'ó', 'o'), 'ú', 'u'), '%')
                OR REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(LOWER(e.lastName), 'á', 'a'), 'é', 'e'),
                    'í', 'i'), 'ó', 'o'), 'ú', 'u')
                    LIKE CONCAT('%', REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(LOWER(:name), 'á', 'a'),
                    'é', 'e'), 'í', 'i'), 'ó', 'o'), 'ú', 'u'), '%')
                OR REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(LOWER(COALESCE(e.secondLastName, '')), 'á', 'a'),
                    'é', 'e'), 'í', 'i'), 'ó', 'o'), 'ú', 'u')
                    LIKE CONCAT('%', REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(LOWER(:name), 'á', 'a'),
                    'é', 'e'), 'í', 'i'), 'ó', 'o'), 'ú', 'u'), '%')
                OR REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(LOWER(CONCAT(
                    e.firstName, ' ', COALESCE(e.middleName, ''), ' ', e.lastName, ' ',
                    COALESCE(e.secondLastName, ''))), 'á', 'a'), 'é', 'e'), 'í', 'i'), 'ó', 'o'), 'ú', 'u')
                    LIKE CONCAT('%', REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(LOWER(:name), 'á', 'a'),
                    'é', 'e'), 'í', 'i'), 'ó', 'o'), 'ú', 'u'), '%')
                OR REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(LOWER(CONCAT(
                    e.firstName, ' ', e.lastName)), 'á', 'a'), 'é', 'e'), 'í', 'i'), 'ó', 'o'), 'ú', 'u')
                    LIKE CONCAT('%', REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(LOWER(:name), 'á', 'a'),
                    'é', 'e'), 'í', 'i'), 'ó', 'o'), 'ú', 'u'), '%')
            ORDER BY e.id
            """)
    List<Employee> searchByName(@Param("name") String name);

    List<Employee> findAllByOrderByIdAsc();
}
