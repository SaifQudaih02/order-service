export type Dish = {
  id: string
  name: string
  description: string
  price: number
  status: string
  inStock: boolean
}

export type Menu = {
  id: string
  dishes: Dish[]
}