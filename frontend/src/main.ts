import './style.css'
import page from 'page'
import { RestaurantPresenter } from './presenter/RestaurantPresenter.class'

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
