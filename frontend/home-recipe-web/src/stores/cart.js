import { defineStore } from 'pinia'

export const useCartStore = defineStore('cart', {
  state: () => ({
    items: []
  }),

  getters: {
    totalItems: (state) => state.items.reduce((sum, item) => sum + item.quantity, 0),
    totalAmount: (state) => state.items.reduce((sum, item) => sum + item.price * item.quantity, 0)
  },

  actions: {
    addItem(recipe) {
      const existing = this.items.find(item => item.recipeId === recipe.id)
      if (existing) {
        existing.quantity++
      } else {
        this.items.push({
          recipeId: recipe.id,
          name: recipe.name,
          price: recipe.price || 0,
          imageUrl: recipe.imageUrl,
          quantity: 1
        })
      }
    },

    removeItem(recipeId) {
      const index = this.items.findIndex(item => item.recipeId === recipeId)
      if (index > -1) {
        this.items.splice(index, 1)
      }
    },

    updateQuantity(recipeId, quantity) {
      const item = this.items.find(item => item.recipeId === recipeId)
      if (item) {
        if (quantity <= 0) {
          this.removeItem(recipeId)
        } else {
          item.quantity = quantity
        }
      }
    },

    clear() {
      this.items = []
    }
  },

  persist: {
    storage: localStorage
  }
})
