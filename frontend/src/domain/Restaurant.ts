export type OpeningHoursDto = {
  day: string
  openAt: string
  closeAt: string
}

export type Restaurant = {
  id: string
  name: string
  address: string
  logoUrl?: string
  typeRestaurant?: string
  openingHours?: OpeningHoursDto[]
}

export type RestaurantLight = {
  id: string
  name: string
  address?: string
}
