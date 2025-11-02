export type OrderDish = {
    dishId: string
    quantity: number
    price?: number
    unitPrice?: number
}

export type OrderLineItem = {
    dishId: string
    quantity: number
    unitPrice: number
}

export type OrderStatus = 
    | 'DRAFT' 
    | 'PLACED' 
    | 'CONFIRMED' 
    | 'ACCEPTED' 
    | 'READY_FOR_PICKUP'
    | 'PICKED_UP'
    | 'DELIVERED'
    | 'REJECTED'

export type Order = {
    id: string
    restaurantId?: string
    ownerId?: string  // Backend might use this instead
    customerId: string
    orderStatus?: OrderStatus  // Frontend field
    state?: OrderStatus        // Backend field
    rejectionReason?: string
    lineItems?: OrderLineItem[]  // Backend uses lineItems
    dishes?: OrderDish[]          // Keep for backwards compatibility
}

export type CreateOrderRequest = {
    restaurantId: string
    customerId: string
    dishes: any[]
}

export type AddDishRequest = {
    ownerId: string
    dishId: string
    quantity: number
}