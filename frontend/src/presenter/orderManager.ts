import { createOrder, addDishToOrder } from '../services/OrderService'
import type { Order } from '../domain/Order'
import type { CartManager } from './cartManager'

export interface OrderRequest {
  restaurantId: string
  customerId: string
  dishes: Array<{ dishId: string; quantity: number }>
}

export class OrderManager {
  private currentOrder: Order | null = null

  
  async createOrderFromCart(
    restaurantId: string,
    customerId: string,
    cart: CartManager
  ): Promise<Order> {
    if (!restaurantId || cart.isEmpty()) {
      throw new Error('Restaurant ID and cart items are required')
    }


    const orderRequest: OrderRequest = {
      restaurantId,
      customerId,
      dishes: []
    }

    this.currentOrder = await createOrder(orderRequest)
    
    if (!this.currentOrder) {
      throw new Error('Failed to create order')
    }

    
    const failedDishes: string[] = []
    for (const [dishId, quantity] of cart.getItemsArray()) {
      const success = await addDishToOrder(this.currentOrder.id, { dishId, quantity })
      if (!success) {
        failedDishes.push(dishId)
        console.error(`Failed to add dish ${dishId} to order`)
      }
    }

    if (failedDishes.length > 0) {
      throw new Error(`Failed to add ${failedDishes.length} dish(es) to order`)
    }

    return this.currentOrder
  }

  
  getCurrentOrder(): Order | null {
    return this.currentOrder
  }

  clearCurrentOrder(): void {
    this.currentOrder = null
  }
}
