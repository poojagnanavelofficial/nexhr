create index idx_employee_last_first on employees(lower(last_name),lower(first_name));
create index idx_employee_job_title on employees(job_title);
create index idx_leave_status_start on leave_requests(status,start_date);
