import { afterEach, expect, it } from 'vitest'
import { cleanup, render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter } from 'react-router-dom'
import App from '../App'

afterEach(cleanup)
function visit(path:string) {
  render(<MemoryRouter initialEntries={[path]}><App /></MemoryRouter>)
}
it('redirects a signed-out visitor to the login form', () => {
  visit('/')
  expect(screen.getByRole('heading',{name:'Welcome back'})).toBeInTheDocument()
  expect(screen.queryByRole('button',{name:'Check in'})).toBeNull()
})
it('explains invalid credentials before issuing a login request', async () => {
  visit('/login')
  await userEvent.click(screen.getByRole('button',{name:'Sign in'}))
  expect(await screen.findByRole('alert')).toHaveTextContent('valid email')
})
it('validates registration password length', async () => {
  visit('/register')
  await userEvent.type(screen.getByLabelText('Work email'),'alex@example.test')
  await userEvent.type(screen.getByLabelText('Password'),'short')
  await userEvent.type(screen.getByLabelText('First name'),'Alex')
  await userEvent.type(screen.getByLabelText('Last name'),'Roy')
  await userEvent.click(screen.getByRole('button',{name:'Create account'}))
  expect(await screen.findByRole('alert')).toHaveTextContent('12 characters')
})
it('opens the administrator-assisted password recovery flow', async () => {
  visit('/login')
  await userEvent.click(screen.getByRole('link',{name:'Forgot password?'}))
  expect(screen.getByLabelText('Recovery code')).toBeInTheDocument()
})
