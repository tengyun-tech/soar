import type { App } from 'vue'
import ownerDirective from '@soar/core/directive/owner'
import permissionDirective from '@soar/core/directive/permission'

export function setupDirective(app: App){
  app.directive('permission', permissionDirective);
  app.directive('owner', ownerDirective)
}
