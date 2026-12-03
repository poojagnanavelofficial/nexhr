package com.nexhr.service;
import org.springframework.jdbc.core.namedparam.*;
import org.springframework.stereotype.Service;
import java.time.*;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Service
public class Reports {
    private final NamedParameterJdbcTemplate db;
    public Reports(NamedParameterJdbcTemplate db){this.db=db;}
    public Map<String,Object> dashboard(){
        var params=Map.of("today",LocalDate.now(ZoneId.of("Asia/Kolkata")));
        var data=new LinkedHashMap<String,Object>(db.queryForMap("""
            select count(*) as total,count(*) filter(where employment_status='ACTIVE') as active,
            count(*) filter(where employment_status<>'ACTIVE') as inactive,
            (select count(*) from attendance where attendance_date=:today and check_in is not null) as present,
            (select count(distinct employee_id) from leave_requests where status='APPROVED' and :today between start_date and end_date) as on_leave,
            (select count(*) from leave_requests where status='PENDING') as pending,
            count(*) filter(where employment_status='ACTIVE' and joining_date<=:today and not exists
              (select 1 from attendance a where a.employee_id=e.id and a.attendance_date=:today and a.check_in is not null)
              and not exists(select 1 from leave_requests l where l.employee_id=e.id and l.status='APPROVED' and :today between l.start_date and l.end_date)) as absent
            from employees e
            """,params));
        data.put("departments",db.queryForList("select coalesce(d.name,'Unassigned') as name,count(*) as total from employees e left join departments d on d.id=e.department_id group by d.name order by total desc",params));
        data.put("trend",db.queryForList("select attendance_date as date,count(check_in) as present from attendance where attendance_date between cast(:today as date)-interval '30 days' and :today group by attendance_date order by attendance_date",params));
        data.put("leaveStatuses",db.queryForList("select status as name,count(*) as total from leave_requests group by status",params));
        data.put("recentEmployees",db.queryForList("select employee_code, first_name,last_name,joining_date from employees order by created_at desc,id desc limit 5",params));
        data.put("recentLeaves",db.queryForList("select e.employee_code,l.leave_type,l.status,l.start_date from leave_requests l join employees e on e.id=l.employee_id order by l.application_date desc limit 5",params));
        return data;
    }
    public List<Map<String,Object>> rows(String kind,LocalDate start,LocalDate end,String department,Long employee,String status){
        if(start.isAfter(end))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid dates");
        if(kind.equals("departments") || kind.equals("monthly") || kind.equals("employee-summary")){
            boolean departments=kind.equals("departments");
            String bucket=departments?"coalesce(d.name,'Unassigned')":kind.equals("monthly")?
                "to_char(a.attendance_date,'YYYY-MM')":"e.employee_code";
            String measure=departments?"count(*) as employees":"count(a.check_in) as days_attended, coalesce(sum(a.working_hours),0) as hours";
            String source=departments?"":" join attendance a on a.employee_id=e.id";
            String dateColumn=departments?"e.joining_date":"a.attendance_date";
            String statusColumn=departments?"e.employment_status":"a.status";
            var args=new MapSqlParameterSource().addValue("start",start).addValue("end",end).addValue("department",department)
                .addValue("employee",employee==null?0:employee).addValue("status",status);
            return db.queryForList("select "+bucket+" as category,"+measure+" from employees e left join departments d on d.id=e.department_id "+source+
                " where "+dateColumn+" between :start and :end and (:department='' or d.name=:department) and (:employee=0 or e.id=:employee) and (:status='' or "+statusColumn+"=:status) group by "+bucket+" order by "+bucket,args);
        }
        if(kind.equals("attendance") && start.equals(end)){
            return db.queryForList("""
                select e.employee_code,e.first_name,e.last_name,d.name as department,cast(:date as date) as attendance_date,
                a.check_in,a.check_out,a.working_hours,coalesce(a.status,'ABSENT') as status
                from employees e left join departments d on e.department_id=d.id
                left join attendance a on a.employee_id=e.id and a.attendance_date=:date
                where (a.id is not null or (e.employment_status='ACTIVE' and e.joining_date<=:date
                   and :date<=current_date and not exists(select 1 from leave_requests l where l.employee_id=e.id
                      and l.status='APPROVED' and :date between l.start_date and l.end_date)))
                and (:department='' or d.name=:department) and (:employee=0 or e.id=:employee)
                and (:status='' or coalesce(a.status,'ABSENT')=:status) order by e.last_name,e.id
                """,Map.of("date",start,"department",department,"employee",employee==null?0:employee,"status",status));
        }
        String select,join,date,condition;
        switch(kind){
            case "employees" -> {select="e.employee_code,e.first_name,e.last_name,e.email,d.name as department,e.job_title,e.joining_date,e.employment_status";join="";date="e.joining_date";condition="e.employment_status";}
            case "attendance" -> {select="e.employee_code,e.first_name,e.last_name,d.name as department,a.attendance_date,a.check_in,a.check_out,a.working_hours,a.status";join=" join attendance a on a.employee_id=e.id ";date="a.attendance_date";condition="a.status";}
            case "leaves" -> {select="l.id,e.employee_code,e.first_name,e.last_name,d.name as department,l.leave_type,l.start_date,l.end_date,l.number_of_days,l.status,l.reason,l.admin_remarks";join=" join leave_requests l on l.employee_id=e.id ";date="l.start_date";condition="l.status";}
            default -> throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        var args=new MapSqlParameterSource().addValue("start",start).addValue("end",end).addValue("department",department).addValue("id",employee==null?0:employee).addValue("status",status);
        return db.queryForList("select "+select+" from employees e left join departments d on e.department_id=d.id "+join+
            " where "+date+" between :start and :end and (:department='' or d.name=:department) and (:id=0 or e.id=:id) and (:status='' or "+condition+"=:status) order by "+date+" desc,e.id",args);
    }
}
