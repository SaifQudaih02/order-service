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

// Default customer ID - should be made configurable in the future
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

  // Initialize managers
  const cart = new CartManager()
  const orderManager = new OrderManager()
  let currentRestaurantId: string | null = null

  async function load() {
    listEl.innerHTML = `
      <div class="loading-spinner"></div>
      <p>Loading restaurants…</p>
    `
    reloadBtn.disabled = true

    try {
      const items = await getRestaurants()
      reloadBtn.disabled = false

      if (!items || items.length === 0) {
        listEl.innerHTML = `<p class="empty-msg">No restaurants found 🥲</p>`
        return
      }

     listEl.innerHTML = items
  .map((r: Restaurant) => {
    // Normalize address if it’s a structured object converted to string
    const address =
      typeof r.address === 'string'
        ? r.address
        : r.address
        ? `${r.address.street || ''} ${r.address.number || ''}, ${r.address.city || ''} ${r.address.postalCode || ''}, ${r.address.country || ''}`
        : ''

    return `
      <article class="restaurant-card clickable" data-id="${r.id}">
        <div class="restaurant-media">
          ${r.logoUrl
            ? `<img src="${r.logoUrl}" alt="${r.name}" />`
            : `<div class="placeholder">🍴</div>`}
        </div>
        <div class="restaurant-content">
          <h3 class="restaurant-name">${r.name}</h3>
          ${
            address
              ? `<p class="restaurant-address">${address}</p>`
              : ''
          }
          ${r.typeRestaurant
            ? `<p class="restaurant-type">🍔 ${r.typeRestaurant}</p>`
            : ''}
          ${
            r.openingHours?.length
              ? `<div class="opening-hours">
                  <strong>🕒 Opening hours:</strong>
                  <ul>
                    ${r.openingHours
                      .map(o => `<li>${o.day}: ${o.openAt.slice(0,5)} – ${o.closeAt.slice(0,5)}</li>`)
                      .join('')}
                  </ul>
                </div>`
              : ''
          }
          <div class="view-menu-hint">
            <p>👆 Click to view menu</p>
          </div>
        </div>
      </article>
    `
  })
  .join('')

      // Add click event listeners to restaurant cards
      const restaurantCards = listEl.querySelectorAll('.restaurant-card')
      restaurantCards.forEach(card => {
        card.addEventListener('click', async () => {
          const restaurantId = card.getAttribute('data-id')
          if (restaurantId) {
            await showRestaurantMenu(restaurantId)
          }
        })
      })

    } catch (err: any) {
      reloadBtn.disabled = false
      listEl.innerHTML = `
        <div class="error-msg">
          <strong>Error:</strong> ${err.message || 'Failed to load restaurants.'}
        </div>
      `
    }
  }

  async function showRestaurantMenu(restaurantId: string) {
    try {
      // Hide restaurants list and show menu view
      listEl.style.display = 'none'
      menuView.style.display = 'block'
      reloadBtn.style.display = 'none'
      backBtn.style.display = 'inline-block'

      menuView.innerHTML = `
        <div class="loading-spinner"></div>
        <p>Loading menu...</p>
      `

      const menu = await getRestaurantMenu(restaurantId)

      if (!menu || !menu.dishes || menu.dishes.length === 0) {
        menuView.innerHTML = `
          <div class="empty-menu">
            <h3>📋 Menu</h3>
            <p>No dishes available at the moment.</p>
          </div>
        `
        return
      }

      currentRestaurantId = restaurantId

      menuView.innerHTML = `
        <div class="menu-container">
          <div class="menu-content">
            <div class="menu-section">
              <header class="menu-header">
                <h3>� Menu</h3>
              </header>
              <div class="dishes-list">
                ${menu.dishes.map(dish => `
                  <div class="dish-card ${!dish.inStock ? 'out-of-stock' : ''}" data-dish-id="${dish.id}">
                    <div class="dish-header">
                      <h4 class="dish-name">${dish.name}</h4>
                      <span class="dish-price">€${dish.price.toFixed(2)}</span>
                    </div>
                    <p class="dish-description">${dish.description}</p>
                    <div class="dish-footer">
                      <span class="dish-status">${dish.status}</span>
                      ${!dish.inStock ? '<span class="out-of-stock-label">❌ Out of stock</span>' : '<span class="in-stock-label">✅ Available</span>'}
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
                `).join('')}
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
                  <button id="create-order-btn" class="create-order-btn" disabled>Create Order</button>
                </div>
              </div>
            </div>
          </div>
        </div>
      `

      // Add event listeners for quantity controls
      setupQuantityControls()
      setupOrderCreation()

    } catch (err: any) {
      menuView.innerHTML = `
        <div class="error-msg">
          <strong>Error:</strong> ${err.message || 'Failed to load menu.'}
        </div>
      `
    }
  }

  function setupQuantityControls() {
    const plusButtons = menuView.querySelectorAll('.quantity-btn.plus')
    const minusButtons = menuView.querySelectorAll('.quantity-btn.minus')

    plusButtons.forEach(button => {
      button.addEventListener('click', () => {
        const dishId = button.getAttribute('data-dish-id')!
        const currentQty = orderItems.get(dishId) || 0
        orderItems.set(dishId, currentQty + 1)
        updateQuantityDisplay(dishId)
        updateCartSummary()
      })
    })

    minusButtons.forEach(button => {
      button.addEventListener('click', () => {
        const dishId = button.getAttribute('data-dish-id')!
        const currentQty = orderItems.get(dishId) || 0
        if (currentQty > 0) {
          orderItems.set(dishId, currentQty - 1)
          if (currentQty - 1 === 0) {
            orderItems.delete(dishId)
          }
          updateQuantityDisplay(dishId)
          updateCartSummary()
        }
      })
    })
  }

  function updateQuantityDisplay(dishId: string) {
    const quantitySpan = menuView.querySelector(`.quantity[data-dish-id="${dishId}"]`)
    if (quantitySpan) {
      quantitySpan.textContent = (orderItems.get(dishId) || 0).toString()
    }
  }

  function updateCartSummary() {
    const cartCount = menuView.querySelector('#cart-count')
    const cartItemsList = menuView.querySelector('#cart-items')
    const createOrderBtn = menuView.querySelector('#create-order-btn') as HTMLButtonElement
    
    const totalItems = Array.from(orderItems.values()).reduce((sum, qty) => sum + qty, 0)
    
    if (cartCount) {
      cartCount.textContent = `${totalItems} item${totalItems !== 1 ? 's' : ''}`
    }
    
    // Update cart items list
    if (cartItemsList) {
      if (orderItems.size === 0) {
        cartItemsList.innerHTML = '<p class="empty-cart">No items in cart</p>'
      } else {
        const cartItemsHtml = Array.from(orderItems.entries()).map(([dishId, quantity]) => {
          // Find the dish details from the menu
          const dishCard = menuView.querySelector(`.dish-card[data-dish-id="${dishId}"]`)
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
        
        cartItemsList.innerHTML = cartItemsHtml
        
        // Add event listeners to cart quantity controls
        setupCartControls()
      }
    }
    
    if (createOrderBtn) {
      createOrderBtn.disabled = totalItems === 0
    }
  }

  function setupCartControls() {
    const cartPlusButtons = menuView.querySelectorAll('.cart-quantity-btn.plus')
    const cartMinusButtons = menuView.querySelectorAll('.cart-quantity-btn.minus')

    cartPlusButtons.forEach(button => {
      button.addEventListener('click', () => {
        const dishId = button.getAttribute('data-dish-id')!
        const currentQty = orderItems.get(dishId) || 0
        orderItems.set(dishId, currentQty + 1)
        updateQuantityDisplay(dishId)
        updateCartSummary()
      })
    })

    cartMinusButtons.forEach(button => {
      button.addEventListener('click', () => {
        const dishId = button.getAttribute('data-dish-id')!
        const currentQty = orderItems.get(dishId) || 0
        if (currentQty > 0) {
          orderItems.set(dishId, currentQty - 1)
          if (currentQty - 1 === 0) {
            orderItems.delete(dishId)
          }
          updateQuantityDisplay(dishId)
          updateCartSummary()
        }
      })
    })
  }

  function setupOrderCreation() {
    const createOrderBtn = menuView.querySelector('#create-order-btn')
    createOrderBtn?.addEventListener('click', async () => {
      await createOrderFromCart()
    })
  }

  async function createOrderFromCart() {
    if (!currentRestaurantId || orderItems.size === 0) {
      alert('Please add items to your order first.')
      return
    }

    const createOrderBtn = menuView.querySelector('#create-order-btn') as HTMLButtonElement
    createOrderBtn.disabled = true
    createOrderBtn.textContent = 'Creating Order...'

    try {
      // Create empty order first
      const orderRequest = {
        restaurantId: currentRestaurantId,
        customerId: "550e8400-e29b-41d4-a716-446655440000", // Fixed customer ID for now
        dishes: []
      }

      currentOrder = await createOrder(orderRequest)
      
      if (!currentOrder) {
        throw new Error('Failed to create order')
      }

      // Add dishes to the order
      let allDishesAdded = true
      for (const [dishId, quantity] of orderItems) {
        const success = await addDishToOrder(currentOrder.id, { dishId, quantity })
        if (!success) {
          allDishesAdded = false
          console.error(`Failed to add dish ${dishId} to order`)
        }
      }

      if (allDishesAdded) {
        alert(`Order created successfully! Order ID: ${currentOrder.id}`)
        // Reset the cart
        orderItems.clear()
        // Refresh the menu to reset quantities
        if (currentRestaurantId) {
          await showRestaurantMenu(currentRestaurantId)
        }
      } else {
        alert('Order was created but some dishes could not be added. Please try again.')
      }

    } catch (error) {
      console.error('Error creating order:', error)
      alert('Failed to create order. Please try again.')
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
    
    // Reset order state when going back
    currentOrder = null
    currentRestaurantId = null
    orderItems.clear()
  }

  reloadBtn.addEventListener('click', load)
  backBtn.addEventListener('click', showRestaurantsList)
  await load()
}
