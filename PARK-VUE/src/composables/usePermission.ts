import { useUserStore } from '@/stores/user'

export function usePermission() {
  const userStore = useUserStore()

  // This is a mock. In real app, userStore would have a permissions array.
  // const permissions = userStore.permissions
  const permissions = ['lot:view', 'lot:edit', 'order:view'] // Mock

  const hasPermission = (permission: string) => {
    return permissions.includes(permission) || permissions.includes('*')
  }

  return { hasPermission }
}
