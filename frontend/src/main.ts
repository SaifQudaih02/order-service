import './style.css'
import page from 'page'
import { RestaurantPresenter } from './presenter/RestaurantPresenter.class'
import { renderPaymentSuccess, attachSuccessHandlers } from './pages/PaymentSuccess'
import { renderPaymentCancel, attachCancelHandlers } from './pages/PaymentCancel'
import { renderOrderTracking, attachTrackingHandlers } from './pages/OrderTracking'

const app = document.querySelector<HTMLDivElement>('#app')!
const presenter = new RestaurantPresenter(app)

page('/', () => {
  page.redirect('/restaurants')
})

page('/restaurants', async () => {
  presenter.resetState()
  await presenter.showRestaurantList()
})

page('/restaurant/:id', async (ctx) => {
  await presenter.showRestaurantMenu(ctx.params.id)
})

// Payment success route
page('/payment/success', (ctx) => {
  const params = new URLSearchParams(ctx.querystring)
  const sessionId = params.get('session_id') || 'unknown'
  
  app.innerHTML = renderPaymentSuccess(sessionId)
  attachSuccessHandlers(app)
})

// Payment cancel route
page('/payment/cancel', () => {
  app.innerHTML = renderPaymentCancel()
  attachCancelHandlers(app)
})

page('/tracking/:orderId', (ctx) => {
  const orderId = ctx.params.orderId
  app.innerHTML = renderOrderTracking(orderId)
  attachTrackingHandlers(app, orderId)
})

page('*', () => {
  app.innerHTML = `
    <div style="padding: 2rem; text-align: center;">
      <h1>404 - Page Not Found</h1>
      <p>The page you're looking for doesn't exist.</p>
      <a href="/restaurants" style="color: #646cff; text-decoration: none;">← Go back home</a>
    </div>
  `
})

page()
