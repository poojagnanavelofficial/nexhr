package com.nexhr;
import com.nexhr.dto.Work.Application;
import com.nexhr.entity.Employee;
import com.nexhr.repository.*;
import com.nexhr.service.WorkService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class WorkServiceTests {
    @Test void backwardsLeaveRangeDoesNotWriteRequest() {
        EntityManager db=mock(EntityManager.class);
        Leaves leaves=mock(Leaves.class);
        WorkService work=new WorkService(db,mock(AttendanceRecords.class),leaves,"Asia/Kolkata");
        LocalDate next=LocalDate.now().plusYears(1);
        assertThrows(ResponseStatusException.class,()->work.apply(7L,new Application("SICK",next,next.minusDays(1),"Recovery")));
        verify(db).find(Employee.class,7L,LockModeType.PESSIMISTIC_WRITE);
        verifyNoInteractions(leaves);
    }
}
