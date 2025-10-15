import { getRestaurants, getRestaurantMenu } from '../services/RestaurantService'
import { CartManager } from './cartManager'
import { OrderManager } from './orderManager'
import {
  renderRestaurantList,
  renderLoadingState,
  renderErrorState,
  attachRestaurantClickHandlers
} from './restaurantListView'
import {
  renderMenuView,
  renderMenuLoadingState,
  renderMenuErrorState,
  updateCartSummary,
  attachQuantityControlHandlers,
  attachCartControlHandlers
} from './menuView'

// DUMMY customer ID 
const DEFAULT_CUSTOMER_ID = "550e8400-e29b-41d4-a716-446655449999"

export async function renderRestaurants(container: HTMLElement) {
  container.innerHTML = `
    <section class="restaurants-container">
      <header class="restaurants-header">
        <h2>🍽️ Restaurants</h2>
        <button id="reload-restaurants" class="reload-btn">↻ Reload</button>
        <button id="back-to-restaurants" class="back-btn" style="display: none;">← Back to Restaurants</button>
      </header>
      <div id="restaurants-list" class="restaurants-list">
        <div class="loading-spinner"></div>
        <p>Loading restaurants…</p>
      </div>
      <div id="menu-view" class="menu-view" style="display: none;">
        <!-- Menu will be rendered here -->
      </div>
    </section>
  `

  const listEl = container.querySelector<HTMLDivElement>('#restaurants-list')!
  const reloadBtn = container.querySelector<HTMLButtonElement>('#reload-restaurants')!
  const backBtn = container.querySelector<HTMLButtonElement>('#back-to-restaurants')!
  const menuView = container.querySelector<HTMLDivElement>('#menu-view')!


  const cart = new CartManager()
  const orderManager = new OrderManager()
  let currentRestaurantId: string | null = null


  async function loadRestaurants() {
    listEl.innerHTML = renderLoadingState()
    reloadBtn.disabled = true

    try {
      const restaurants = await getRestaurants()
      reloadBtn.disabled = false

      listEl.innerHTML = renderRestaurantList(restaurants)
      attachRestaurantClickHandlers(listEl, showRestaurantMenu)

    } catch (err: any) {
      reloadBtn.disabled = false
      listEl.innerHTML = renderErrorState(err.message)
    }
  }

  
  async function showRestaurantMenu(restaurantId: string) {
    try {
      listEl.style.display = 'none'
      menuView.style.display = 'block'
      reloadBtn.style.display = 'none'
      backBtn.style.display = 'inline-block'

      menuView.innerHTML = renderMenuLoadingState()

      const menu = await getRestaurantMenu(restaurantId)
      
      if (!menu) {
        menuView.innerHTML = renderMenuErrorState('Menu not found')
        return
      }
      
      currentRestaurantId = restaurantId

      menuView.innerHTML = renderMenuView(menu)

      setupMenuEventHandlers()

    } catch (err: any) {
      menuView.innerHTML = renderMenuErrorState(err.message)
    }
  }


  function setupMenuEventHandlers() {
    attachQuantityControlHandlers(menuView, cart, handleCartUpdate)
    
    
    const createOrderBtn = menuView.querySelector('#create-order-btn')
    createOrderBtn?.addEventListener('click', handleCreateOrder)
    
   
    handleCartUpdate()
  }

  function handleCartUpdate() {
    updateCartSummary(menuView, cart)
    
    attachCartControlHandlers(menuView, cart, handleCartUpdate)
  }

  
  async function handleCreateOrder() {
    if (!currentRestaurantId || cart.isEmpty()) {
      alert('Please add items to your order first.')
      return
    }

    const createOrderBtn = menuView.querySelector('#create-order-btn') as HTMLButtonElement
    createOrderBtn.disabled = true
    createOrderBtn.textContent = 'Creating Order...'

    try {
      const order = await orderManager.createOrderFromCart(
        currentRestaurantId,
        DEFAULT_CUSTOMER_ID,
        cart
      )

      alert(`Order created successfully! Order ID: ${order.id}`)
     
      cart.clear()
      if (currentRestaurantId) {
        await showRestaurantMenu(currentRestaurantId)
      }

    } catch (error: any) {
      console.error('Error creating order:', error)
      alert(error.message || 'Failed to create order. Please try again.')
    } finally {
      createOrderBtn.disabled = false
      createOrderBtn.textContent = 'Create Order'
    }
  }

  
  function showRestaurantsList() {
    listEl.style.display = 'block'
    menuView.style.display = 'none'
    reloadBtn.style.display = 'inline-block'
    backBtn.style.display = 'none'
    
    orderManager.clearCurrentOrder()
    currentRestaurantId = null
    cart.clear()
  }

  reloadBtn.addEventListener('click', loadRestaurants)
  backBtn.addEventListener('click', showRestaurantsList)

  await loadRestaurants()
}
