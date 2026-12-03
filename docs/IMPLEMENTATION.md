# Implementation and deployment

## Product modules
1. Overview dashboard and workforce KPIs
2. People directory and employee profiles
3. Attendance and time tracking
4. Time-off requests and approvals
5. Payroll summaries and payslips
6. Recruitment pipeline
7. Document management
8. People analytics
9. Workspace settings and role-based access

## Security checklist
- Configure a strong JWT signing secret through the hosting provider's secret manager.
- Enforce HTTPS and restrictive CORS origins.
- Use least-privilege roles for HR, managers and employees.
- Do not use demo data for real payroll or employee records.
- Add audit events for profile, leave and payroll mutations before production use.

## Deploy
- Frontend: import this repository into Vercel and set Root Directory to `frontend`; Build Command `npm run build`; Output Directory `dist`.
- Backend: deploy the root Dockerfile to Render and attach a PostgreSQL database. Set the environment variables documented in `application.yml`.
- Update `VITE_API_URL` with the deployed API URL and redeploy the frontend.
