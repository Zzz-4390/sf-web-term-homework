export function hasRole(roles) {
  const userInfo = JSON.parse(localStorage.getItem('userInfo') || 'null')
  if (!userInfo || !userInfo.roles) return false

  const userRoles = userInfo.roles
  if (typeof roles === 'string') {
    return userRoles.includes(roles)
  }
  if (Array.isArray(roles)) {
    return roles.some((role) => userRoles.includes(role))
  }
  return false
}

export function hasAllRoles(roles) {
  const userInfo = JSON.parse(localStorage.getItem('userInfo') || 'null')
  if (!userInfo || !userInfo.roles) return false

  return roles.every((role) => userInfo.roles.includes(role))
}

export function isAdmin() {
  return hasRole('ADMIN')
}

export function isOrdinary() {
  return hasRole('STUDENT')
}

export const permissionDirective = {
  mounted(el, binding) {
    const roles = binding.value
    if (roles && !hasRole(roles)) {
      el.parentNode?.removeChild(el)
    }
  }
}
