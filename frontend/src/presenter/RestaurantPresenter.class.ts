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
        customerData
      )

      console.log('✅ Step 1 complete - Order ID:', order.id)

      // Store customer data and orderId
      sessionStorage.setItem('lastOrderId', order.id)
      sessionStorage.setItem('customerData', JSON.stringify(customerData))

      // 2. Place the order (DRAFT -> PLACED) - includes validation
      console.log('🔵 Step 2: Placing order and validating dishes...')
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
      
      // Show validation error to user
      const errorMessage = this.extractValidationError(error.message)
      this.showValidationError(errorMessage)
      
      if (submitBtn) {
        submitBtn.disabled = false
        submitBtn.textContent = 'Continue to Payment'
      }
    }
  }

  private extractValidationError(errorMessage: string): string {
    console.log('🔍 Extracting validation error from:', errorMessage)
    
    // Try different patterns
    const patterns = [
      /Failed to place order: (.+)/,
      /message[":]+\s*"?([^"]+)"?/i,
      /error[":]+\s*"?([^"]+)"?/i,
      /reason[":]+\s*"?([^"]+)"?/i
    ]
    
    for (const pattern of patterns) {
      const match = errorMessage.match(pattern)
      if (match && match[1]) {
        console.log('✅ Extracted:', match[1])
        return match[1]
      }
    }
    
    console.log('⚠️ No pattern matched, returning full message')
    return errorMessage
  }

  private showValidationError(message: string): void {
    const viewContainer = this.getViewContainer()
    const existingError = viewContainer.querySelector('.validation-error')
    
    if (existingError) {
      existingError.remove()
    }

    const errorDiv = document.createElement('div')
    errorDiv.className = 'validation-error'
    errorDiv.innerHTML = `
      <h4>⚠️ Order Validation Failed</h4>
      <p><strong>Issue:</strong> ${message}</p>
      <p class="error-hint">💡 Please return to the menu to review your order. Some dishes may no longer be available or prices may have changed.</p>
    `

    const form = viewContainer.querySelector('.checkout-form-container')
    if (form) {
      form.insertAdjacentElement('beforebegin', errorDiv)
      errorDiv.scrollIntoView({ behavior: 'smooth', block: 'center' })
    }
  }

  private async placeOrder(orderId: string): Promise<void> {
    console.log('🔵 Placing order:', orderId)
    
    const placeResponse = await fetch(`http://localhost:9090/api/orders/${orderId}/place`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' }
    })
    
    console.log('🔵 Place order response status:', placeResponse.status)
    console.log('🔵 Place order response headers:', Object.fromEntries(placeResponse.headers.entries()))
    
    if (!placeResponse.ok) {
      let errorMessage = 'Failed to place order'
      
      try {
        const contentType = placeResponse.headers.get('content-type')
        console.log('🔵 Error content-type:', contentType)
        
        if (contentType && contentType.includes('application/json')) {
          const errorData = await placeResponse.json()
          console.error('❌ JSON error response:', errorData)
          errorMessage = errorData.message || errorData.error || errorData.reason || JSON.stringify(errorData)
        } else {
          const errorText = await placeResponse.text()
          console.error('❌ Text error response:', errorText)
          if (errorText.trim()) {
            errorMessage = errorText
          }
        }
      } catch (parseError) {
        console.error('❌ Could not parse error response:', parseError)
      }
      
      console.error('❌ Final error message:', errorMessage)
      throw new Error(errorMessage)
    }
    
    console.log('✅ Order placed (status: PLACED)')
  }

  resetState(): void {
    this.orderManager.clearCurrentOrder()
    this.currentRestaurantId = null
    this.cart.clear()
  }
}
