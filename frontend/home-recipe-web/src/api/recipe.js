import request from '@/utils/request'

export function getRecipes(params) {
  return request.get('/recipes', { params })
}

export function getRecipeById(id) {
  return request.get(`/recipes/${id}`)
}

export function createRecipe(data) {
  return request.post('/recipes', data)
}

export function updateRecipe(id, data) {
  return request.put(`/recipes/${id}`, data)
}

export function deleteRecipe(id) {
  return request.delete(`/recipes/${id}`)
}

export function toggleRecipeAvailability(id) {
  return request.patch(`/recipes/${id}/availability`)
}

export function getCategories() {
  return request.get('/recipes/categories')
}
