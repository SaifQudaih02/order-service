import type { Order } from '../domain/Order'
import type { CartManager } from './cartManager'

const API_BASE = import.meta.env.VITE_API_BASE || 'http://localhost:9090/api'

export interface OrderRequest {
  restaurantId: string
  customerId: string
}

export class OrderManager {
  private currentOrder: Order | null = null

  getCurrentOrder(): Order | null {
    return this.currentOrder
  }

  clearCurrentOrder(): void {
    this.currentOrder = null
  }

  async createOrderFromCart(
    restaurantId: string,
    _customerId: string,
    cart: CartManager,
    customerData?: {
      name: string
      email: string
      street: string
      number: string
      city: string
      postalCode: string
      country: string
    }
  ): Promise<Order> {
    const orderData = customerData || {
      name: 'Test User',
      email: 'test@example.com',
      street: 'Test Street',
      number: '123',
      city: 'Test City',
      postalCode: '1234',
      country: 'Belgium'
    }

    console.log('🔵 Creating order with data:', orderData)

    // Send data in CreateOrderDto format: { ownerId, customer }
    const requestBody = {
      ownerId: restaurantId,
      customer: orderData
    }

    const response = await fetch(`${API_BASE}/orders`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(requestBody),
    })

    if (!response.ok) {
      const errorText = await response.text()
      console.error('❌ Create order failed:', response.status, errorText)
      throw new Error(`Failed to create order: ${response.statusText}`)
    }

    const order: Order = await response.json()
    console.log('✅ Order created:', order)

    if (!order.id) {
      throw new Error('Order ID is missing from response')
    }

    this.currentOrder = order

    // Add dishes to order
    console.log('🔵 Adding dishes to order...')
    const cartItems = cart.getItems()
    console.log('🔵 Cart items:', cartItems)
    
    for (const [dishId, quantity] of cartItems) {
      console.log(`🔵 Adding dish ${dishId} with quantity ${quantity}`)
      await this.addDishToOrder(order.id, restaurantId, dishId, quantity)
    }

    console.log('✅ All dishes added to order')
    return order
  }

  async addDishToOrder(
    orderId: string,
    ownerId: string,
    dishId: string,
    quantity: number
  ): Promise<void> {
    const response = await fetch(`${API_BASE}/orders/${orderId}/dishes`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ ownerId, dishId, quantity }),
    })

    if (!response.ok) {
      throw new Error('Failed to add dish to order')
    }
  }
}
