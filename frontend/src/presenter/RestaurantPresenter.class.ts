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
import page from 'page'
import { createCheckoutSession, redirectToCheckout } from '../services/PaymentService'
import { renderCheckoutForm, attachCheckoutFormHandlers, type CheckoutFormData } from '../pages/CheckoutForm'

const DEFAULT_CUSTOMER_ID = "550e8400-e29b-41d4-a716-446655449999"

export class RestaurantPresenter {
  private container: HTMLElement
  private cart: CartManager
  private orderManager: OrderManager
  private currentRestaurantId: string | null = null

  constructor(container: HTMLElement) {
    this.container = container
    this.cart = new CartManager()
    this.orderManager = new OrderManager()
    this.initializeLayout()
  }

  private initializeLayout(): void {
    this.container.innerHTML = `
      <section class="restaurants-container">
        <header class="restaurants-header">
          <h2>🍽️ Restaurants</h2>
          <button id="reload-restaurants" class="reload-btn">↻ Reload</button>
        </header>
        <div id="view-container">
          <!-- Dynamic content will be rendered here -->
        </div>
      </section>
    `
  }

  private getViewContainer(): HTMLElement {
    return this.container.querySelector<HTMLElement>('#view-container')!
  }

  private getReloadButton(): HTMLButtonElement {
    return this.container.querySelector<HTMLButtonElement>('#reload-restaurants')!
  }

  async showRestaurantList(): Promise<void> {
    const viewContainer = this.getViewContainer()
    const reloadBtn = this.getReloadButton()
    
    viewContainer.innerHTML = `<div id="restaurants-list" class="restaurants-list"></div>`
    const listEl = viewContainer.querySelector<HTMLDivElement>('#restaurants-list')!

    listEl.innerHTML = renderLoadingState()
    reloadBtn.disabled = true

    try {
      const restaurants = await getRestaurants()
      reloadBtn.disabled = false

      listEl.innerHTML = renderRestaurantList(restaurants)
      
      attachRestaurantClickHandlers(listEl, (restaurantId: string) => {
        page(`/restaurant/${restaurantId}`)
      })

      const reloadHandler = () => this.showRestaurantList()
      reloadBtn.removeEventListener('click', reloadHandler)
      reloadBtn.addEventListener('click', reloadHandler)

    } catch (err: any) {
      reloadBtn.disabled = false
      listEl.innerHTML = renderErrorState(err.message)
    }
  }

  async showRestaurantMenu(restaurantId: string): Promise<void> {
    const viewContainer = this.getViewContainer()

    viewContainer.innerHTML = `
      <div class="menu-navigation">
        <button id="back-to-list" class="back-btn">← Back to Restaurants</button>
      </div>
      <div id="menu-view" class="menu-view"></div>
    `

    const menuView = viewContainer.querySelector<HTMLDivElement>('#menu-view')!
    const backBtn = viewContainer.querySelector<HTMLButtonElement>('#back-to-list')!

    backBtn.addEventListener('click', () => {
      page('/restaurants')
    })

    try {
      menuView.innerHTML = renderMenuLoadingState()

      const menu = await getRestaurantMenu(restaurantId)
      
      if (!menu) {
        menuView.innerHTML = renderMenuErrorState('Menu not found')
        return
      }
      
      this.currentRestaurantId = restaurantId
      menuView.innerHTML = renderMenuView(menu)

      this.setupMenuEventHandlers(menuView)

    } catch (err: any) {
      menuView.innerHTML = renderMenuErrorState(err.message)
    }
  }

  private setupMenuEventHandlers(menuView: HTMLElement): void {
    attachQuantityControlHandlers(menuView, this.cart, () => this.handleCartUpdate(menuView))
    
    const createOrderBtn = menuView.querySelector('#create-order-btn')
    createOrderBtn?.addEventListener('click', () => this.handleCheckout())
    
    this.handleCartUpdate(menuView)
  }

  private handleCartUpdate(menuView: HTMLElement): void {
    updateCartSummary(menuView, this.cart)
    attachCartControlHandlers(menuView, this.cart, () => this.handleCartUpdate(menuView))
  }

  private async handleCheckout(): Promise<void> {
    if (!this.currentRestaurantId || this.cart.isEmpty()) {
      alert('Please add items to your order first.')
      return
    }

    // Show checkout form instead of direct redirect
    this.showCheckoutForm()
  }

  private showCheckoutForm(): void {
    const viewContainer = this.getViewContainer()

    viewContainer.innerHTML = `
      <div class="menu-navigation">
        <button id="back-to-menu" class="back-btn">← Back to Menu</button>
      </div>
      ${renderCheckoutForm()}
    `

    const backBtn = viewContainer.querySelector('#back-to-menu')
    backBtn?.addEventListener('click', () => {
      // Go back to restaurant menu
      if (this.currentRestaurantId) {
        this.showRestaurantMenu(this.currentRestaurantId)
      }
    })

    attachCheckoutFormHandlers(
      viewContainer,
      (data) => this.processCheckout(data),
      () => {
        if (this.currentRestaurantId) {
          this.showRestaurantMenu(this.currentRestaurantId)
        }
      }
    )
  }

  private async processCheckout(customerData: CheckoutFormData): Promise<void> {
    if (!this.currentRestaurantId) return

    const submitBtn = document.querySelector('#submit-checkout') as HTMLButtonElement
    
    try {
      if (submitBtn) {
        submitBtn.disabled = true
        submitBtn.textContent = 'Processing...'
      }

      console.log('🔵 Step 1: Creating order with customer data...')
      console.log('Customer:', customerData)

      // 1. Create order from cart WITH customer data
      const order = await this.orderManager.createOrderFromCart(
        this.currentRestaurantId,
        DEFAULT_CUSTOMER_ID,
        this.cart,
        customerData // Pass customer data here!
      )

      console.log('✅ Step 1 complete - Order ID:', order.id)

      // Store customer data and orderId
      sessionStorage.setItem('lastOrderId', order.id)
      sessionStorage.setItem('customerData', JSON.stringify(customerData))

      // 2. Place the order (DRAFT -> PLACED)
      console.log('🔵 Step 2: Placing order...')
      await this.placeOrder(order.id)

      // 3. Create Stripe checkout session
      console.log('🔵 Step 3: Creating checkout session...')
      const checkoutSession = await createCheckoutSession(order.id)

      console.log('✅ Step 3 complete - Session:', checkoutSession.sessionId)

      // 4. Redirect to Stripe Checkout
      console.log('🔵 Step 4: Redirecting to Stripe...')
      redirectToCheckout(checkoutSession.url)

    } catch (error: any) {
      console.error('❌ Checkout failed:', error)
      if (submitBtn) {
        submitBtn.disabled = false
        submitBtn.textContent = 'Continue to Payment'
      }
      alert(`Checkout failed: ${error.message}`)
    }
  }

  private async placeOrder(orderId: string): Promise<void> {
    const placeResponse = await fetch(`http://localhost:9090/api/orders/${orderId}/place`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' }
    })
    
    if (!placeResponse.ok) {
      throw new Error('Failed to place order')
    }
    
    console.log('✅ Order placed (status: PLACED)')
  }

  resetState(): void {
    this.orderManager.clearCurrentOrder()
    this.currentRestaurantId = null
    this.cart.clear()
  }
}
