import type { Menu } from '../domain/Menu'
import type { CartManager } from './cartManager'

interface Dish {
  id: string
  name: string
  description: string
  price: number
  status: string
  inStock: boolean
}

export function renderDishCard(dish: Dish): string {
  return `
    <div class="dish-card ${!dish.inStock ? 'out-of-stock' : ''}" data-dish-id="${dish.id}">
      <div class="dish-header">
        <h4 class="dish-name">${dish.name}</h4>
        <span class="dish-price">€${dish.price.toFixed(2)}</span>
      </div>
      <p class="dish-description">${dish.description}</p>
      <div class="dish-footer">
        <span class="dish-status">${dish.status}</span>
        ${!dish.inStock 
          ? '<span class="out-of-stock-label">❌ Out of stock</span>' 
          : '<span class="in-stock-label">✅ Available</span>'}
      </div>
      ${dish.inStock ? `
        <div class="dish-actions">
          <div class="quantity-controls">
            <button class="quantity-btn minus" data-dish-id="${dish.id}">-</button>
            <span class="quantity" data-dish-id="${dish.id}">0</span>
            <button class="quantity-btn plus" data-dish-id="${dish.id}">+</button>
          </div>
        </div>
      ` : ''}
    </div>
  `
}

export function renderCartItems(cart: CartManager, menuContainer: HTMLElement): string {
  if (cart.isEmpty()) {
    return '<p class="empty-cart">No items in cart</p>'
  }

  return cart.getItemsArray().map(([dishId, quantity]) => {
    const dishCard = menuContainer.querySelector(`.dish-card[data-dish-id="${dishId}"]`)
    const dishName = dishCard?.querySelector('.dish-name')?.textContent || 'Unknown Dish'
    const dishPriceText = dishCard?.querySelector('.dish-price')?.textContent || '€0.00'
    
    return `
      <div class="cart-item" data-dish-id="${dishId}">
        <div class="cart-item-info">
          <span class="cart-item-name">${dishName}</span>
          <span class="cart-item-price">${dishPriceText} × ${quantity}</span>
        </div>
        <div class="cart-item-controls">
          <button class="cart-quantity-btn minus" data-dish-id="${dishId}">-</button>
          <span class="cart-quantity">${quantity}</span>
          <button class="cart-quantity-btn plus" data-dish-id="${dishId}">+</button>
        </div>
      </div>
    `
  }).join('')
}

export function renderMenuView(menu: Menu): string {
  if (!menu || !menu.dishes || menu.dishes.length === 0) {
    return `
      <div class="empty-menu">
        <h3>📋 Menu</h3>
        <p>No dishes available at the moment.</p>
      </div>
    `
  }

  return `
    <div class="menu-container">
      <div class="menu-content">
        <div class="menu-section">
          <header class="menu-header">
            <h3>📋 Menu</h3>
          </header>
          <div class="dishes-list">
            ${menu.dishes.map(dish => renderDishCard(dish)).join('')}
          </div>
        </div>
        
        <div class="cart-section">
          <div class="cart-container">
            <h4>🛒 Your Order</h4>
            <div id="cart-items" class="cart-items-list">
              <p class="empty-cart">No items in cart</p>
            </div>
            <div class="cart-footer">
              <div class="cart-total">
                <span id="cart-count">0 items</span>
              </div>
              <button id="create-order-btn" class="create-order-btn" disabled>Checkout</button>
            </div>
          </div>
        </div>
      </div>
    </div>
  `
}

export function renderMenuLoadingState(): string {
  return `
    <div class="loading-spinner"></div>
    <p>Loading menu...</p>
  `
}

export function renderMenuErrorState(errorMessage: string): string {
  return `
    <div class="error-msg">
      <strong>Error:</strong> ${errorMessage || 'Failed to load menu.'}
    </div>
  `
}

export function updateQuantityDisplay(container: HTMLElement, dishId: string, quantity: number): void {
  const quantitySpan = container.querySelector(`.quantity[data-dish-id="${dishId}"]`)
  if (quantitySpan) {
    quantitySpan.textContent = quantity.toString()
  }
}

export function updateCartSummary(container: HTMLElement, cart: CartManager): void {
  const cartCount = container.querySelector('#cart-count')
  const cartItemsList = container.querySelector('#cart-items')
  const createOrderBtn = container.querySelector('#create-order-btn') as HTMLButtonElement
  
  const totalItems = cart.getTotalItems()
  
  if (cartCount) {
    cartCount.textContent = `${totalItems} item${totalItems !== 1 ? 's' : ''}`
  }
  
  if (cartItemsList) {
    cartItemsList.innerHTML = renderCartItems(cart, container)
  }
  
  if (createOrderBtn) {
    createOrderBtn.disabled = cart.isEmpty()
  }
}

export function attachQuantityControlHandlers(
  container: HTMLElement,
  cart: CartManager,
  onUpdate: () => void
): void {
  const plusButtons = container.querySelectorAll('.quantity-btn.plus')
  const minusButtons = container.querySelectorAll('.quantity-btn.minus')

  plusButtons.forEach(button => {
    button.addEventListener('click', () => {
      const dishId = button.getAttribute('data-dish-id')!
      cart.addItem(dishId, 1)
      updateQuantityDisplay(container, dishId, cart.getQuantity(dishId))
      onUpdate()
    })
  })

  minusButtons.forEach(button => {
    button.addEventListener('click', () => {
      const dishId = button.getAttribute('data-dish-id')!
      if (cart.getQuantity(dishId) > 0) {
        cart.removeItem(dishId, 1)
        updateQuantityDisplay(container, dishId, cart.getQuantity(dishId))
        onUpdate()
      }
    })
  })
}

export function attachCartControlHandlers(
  container: HTMLElement,
  cart: CartManager,
  onUpdate: () => void
): void {
  const cartPlusButtons = container.querySelectorAll('.cart-quantity-btn.plus')
  const cartMinusButtons = container.querySelectorAll('.cart-quantity-btn.minus')

  cartPlusButtons.forEach(button => {
    button.addEventListener('click', () => {
      const dishId = button.getAttribute('data-dish-id')!
      cart.addItem(dishId, 1)
      updateQuantityDisplay(container, dishId, cart.getQuantity(dishId))
      onUpdate()
    })
  })

  cartMinusButtons.forEach(button => {
    button.addEventListener('click', () => {
      const dishId = button.getAttribute('data-dish-id')!
      if (cart.getQuantity(dishId) > 0) {
        cart.removeItem(dishId, 1)
        updateQuantityDisplay(container, dishId, cart.getQuantity(dishId))
        onUpdate()
      }
    })
  })
}

export function showCheckoutLoading(button: HTMLButtonElement): void {
  button.disabled = true
  button.innerHTML = '<span class="loading-spinner"></span> Redirecting to payment...'
}

export function showCheckoutError(button: HTMLButtonElement, message: string): void {
  button.disabled = false
  button.innerHTML = 'Checkout'
  alert(`Payment error: ${message}`)
}
