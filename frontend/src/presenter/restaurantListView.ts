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

// Determine if a restaurant is open right now based on its opening hours
function isRestaurantOpen(openingHours?: OpeningHour[]): boolean {
  if (!openingHours || openingHours.length === 0) {
    // Assumption: if no opening hours are provided, consider it open (don’t block navigation)
    return true
  }

  const now = new Date()
  const currentDayIndex = now.getDay() // 0 = Sunday ... 6 = Saturday
  const minutesNow = now.getHours() * 60 + now.getMinutes()

  const dayMapFull = ['SUNDAY','MONDAY','TUESDAY','WEDNESDAY','THURSDAY','FRIDAY','SATURDAY']
  const dayMapShort = ['SUN','MON','TUE','WED','THU','FRI','SAT']

  const normalizeDayToIndex = (day: string): number | null => {
    const d = (day || '').trim().toUpperCase()
    // Try exact full name
    const fullIdx = dayMapFull.indexOf(d)
    if (fullIdx !== -1) return fullIdx
    // Try short name (first three letters)
    const short = d.slice(0, 3)
    const shortIdx = dayMapShort.indexOf(short)
    if (shortIdx !== -1) return shortIdx
    return null
  }

  const parseTimeToMinutes = (t: string): number => {
    // Accept HH:MM or HH:MM:SS
    const [hh, mm] = (t || '00:00').split(':').map(Number)
    return (hh || 0) * 60 + (mm || 0)
  }

  // Evaluate any window that includes now
  return openingHours.some(({ day, openAt, closeAt }) => {
    const idx = normalizeDayToIndex(day)
    if (idx === null) return false

    const start = parseTimeToMinutes(openAt)
    const end = parseTimeToMinutes(closeAt)

    if (idx === currentDayIndex) {
      // Same-day window
      if (start <= end) {
        // Normal case
        return minutesNow >= start && minutesNow < end
      } else {
        // Overnight window: e.g., 22:00 – 02:00
        // Open if now >= start (today) OR now < end (after midnight)
        return minutesNow >= start || minutesNow < end
      }
    }

    // If window starts previous day and runs past midnight into today
    // Example: it's Monday (1), hours are Sunday with 22:00–02:00
    const prevDay = (currentDayIndex + 6) % 7
    if (idx === prevDay && start > end) {
      // We are after midnight, check if now < end
      return minutesNow < end
    }

    return false
  })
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
  const isOpen = isRestaurantOpen(restaurant.openingHours)
  const address = normalizeAddress(restaurant.address)

  return `
    <article class="restaurant-card ${isOpen ? 'clickable' : 'closed'}" data-id="${restaurant.id}">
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
        ${isOpen
          ? `<div class="view-menu-hint"><p>👆 Click to view menu</p></div>`
          : `<div class="view-menu-hint closed"><p>⏳ Closed now</p></div>`
        }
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
  // Only attach handlers to cards explicitly marked clickable
  const restaurantCards = container.querySelectorAll('.restaurant-card.clickable')
  restaurantCards.forEach(card => {
    card.addEventListener('click', () => {
      const restaurantId = card.getAttribute('data-id')
      if (restaurantId) {
        onRestaurantClick(restaurantId)
      }
    })
  })
}
