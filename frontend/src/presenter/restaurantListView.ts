interface OpeningHour {
  day: string
  openAt: string
  closeAt: string
}

interface Restaurant {
  id: string
  name: string
  address?: string | any
  logoUrl?: string
  typeRestaurant?: string
  openingHours?: OpeningHour[]
}

function normalizeAddress(address: any): string {
  if (typeof address === 'string') {
    return address
  }
  
  if (address && typeof address === 'object') {
    const parts = [
      address.street || '',
      address.number || '',
      address.city || '',
      address.postalCode || '',
      address.country || ''
    ].filter(Boolean)
    
    return parts.join(', ')
  }
  
  return ''
}

export function renderRestaurantCard(restaurant: Restaurant): string {
  const address = normalizeAddress(restaurant.address)

  return `
    <article class="restaurant-card clickable" data-id="${restaurant.id}">
      <div class="restaurant-media">
        ${restaurant.logoUrl
          ? `<img src="${restaurant.logoUrl}" alt="${restaurant.name}" />`
          : `<div class="placeholder">🍴</div>`}
      </div>
      <div class="restaurant-content">
        <h3 class="restaurant-name">${restaurant.name}</h3>
        ${address ? `<p class="restaurant-address">${address}</p>` : ''}
        ${restaurant.typeRestaurant
          ? `<p class="restaurant-type">🍔 ${restaurant.typeRestaurant}</p>`
          : ''}
        ${
          restaurant.openingHours?.length
            ? `<div class="opening-hours">
                <strong>🕒 Opening hours:</strong>
                <ul>
                  ${restaurant.openingHours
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
}


export function renderRestaurantList(restaurants: Restaurant[]): string {
  if (!restaurants || restaurants.length === 0) {
    return `<p class="empty-msg">No restaurants found 🥲</p>`
  }

  return restaurants
    .map(restaurant => renderRestaurantCard(restaurant))
    .join('')
}


export function renderLoadingState(): string {
  return `
    <div class="loading-spinner"></div>
    <p>Loading restaurants…</p>
  `
}


export function renderErrorState(errorMessage: string): string {
  return `
    <div class="error-msg">
      <strong>Error:</strong> ${errorMessage || 'Failed to load restaurants.'}
    </div>
  `
}


export function attachRestaurantClickHandlers(
  container: HTMLElement,
  onRestaurantClick: (restaurantId: string) => void
): void {
  const restaurantCards = container.querySelectorAll('.restaurant-card')
  restaurantCards.forEach(card => {
    card.addEventListener('click', () => {
      const restaurantId = card.getAttribute('data-id')
      if (restaurantId) {
        onRestaurantClick(restaurantId)
      }
    })
  })
}
