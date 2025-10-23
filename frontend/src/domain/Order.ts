export type OrderDish = {
  dishId: string
  quantity: number
}

export type CreateOrderRequest = {
  restaurantId: string
  customerId: string
}

export type AddDishRequest = {
  dishId: string
  quantity: number
}

export type Order = {
  id: string
  restaurantId: string
  customerId: string
  dishes: OrderDish[]
  status?: string
  createdAt?: string
  rejectionReason?: string
}