import './style.css'
import { renderRestaurants } from './presenter/restaurantPresenter'

const app = document.querySelector<HTMLDivElement>('#app')!
renderRestaurants(app).catch(err => {
  app.innerHTML = `<pre style="color:crimson">${err.message}</pre>`
})
