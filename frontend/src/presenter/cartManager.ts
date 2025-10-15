export interface CartItem {
  dishId: string
  dishName: string
  dishPrice: number
  quantity: number
}

export class CartManager {
  private items: Map<string, number> = new Map()

  addItem(dishId: string, quantity: number = 1): void {
    const currentQty = this.items.get(dishId) || 0
    this.items.set(dishId, currentQty + quantity)
  }

  removeItem(dishId: string, quantity: number = 1): void {
    const currentQty = this.items.get(dishId) || 0
    const newQty = Math.max(0, currentQty - quantity)
    
    if (newQty === 0) {
      this.items.delete(dishId)
    } else {
      this.items.set(dishId, newQty)
    }
  }

  setQuantity(dishId: string, quantity: number): void {
    if (quantity <= 0) {
      this.items.delete(dishId)
    } else {
      this.items.set(dishId, quantity)
    }
  }

  getQuantity(dishId: string): number {
    return this.items.get(dishId) || 0
  }

  getTotalItems(): number {
    return Array.from(this.items.values()).reduce((sum, qty) => sum + qty, 0)
  }

  getItems(): Map<string, number> {
    return new Map(this.items)
  }

  getItemsArray(): Array<[string, number]> {
    return Array.from(this.items.entries())
  }

  isEmpty(): boolean {
    return this.items.size === 0
  }

  clear(): void {
    this.items.clear()
  }

  getSize(): number {
    return this.items.size
  }
}
