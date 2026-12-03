create function record_hr_change() returns trigger language plpgsql as $$
begin
  insert into audit_logs(user_id, action, entity_type, entity_id)
  values(nullif(current_setting('nexhr.actor_id', true),'')::bigint, TG_OP, TG_TABLE_NAME, NEW.id);
  return NEW;
end;
$$;
create trigger employee_change after insert or update on employees for each row execute function record_hr_change();
create trigger attendance_change after insert or update on attendance for each row execute function record_hr_change();
create trigger leave_change after insert or update on leave_requests for each row execute function record_hr_change();
