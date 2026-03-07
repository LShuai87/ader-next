import type { RouteRecordRaw } from 'vue-router'

import AppShell from '@/shells/app/AppShell.vue'
import LoginView from '@/modules/auth/views/LoginView.vue'
import HomeView from '@/modules/workspace/views/HomeView.vue'
import RoleListView from '@/modules/system/views/RoleListView.vue'
import SalesOrderListView from '@/modules/sales/views/SalesOrderListView.vue'
import InventoryTxnListView from '@/modules/inventory/views/InventoryTxnListView.vue'
import InventoryBalanceView from '@/modules/inventory/views/InventoryBalanceView.vue'

export const appRoutes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'auth.login',
    component: LoginView,
    meta: {
      title: '登录',
      requiresAuth: false,
    },
  },
  {
    path: '/',
    component: AppShell,
    meta: {
      requiresAuth: true,
    },
    children: [
      {
        path: '',
        redirect: {
          name: 'dashboard.home',
        },
      },
      {
        path: 'dashboard',
        name: 'dashboard.home',
        component: HomeView,
        meta: {
          title: '工作台',
          requiresAuth: true,
          pagePermCode: 'dashboard.home.page',
        },
      },
      {
        path: 'system/roles',
        name: 'system.role.list',
        component: RoleListView,
        meta: {
          title: '角色管理',
          requiresAuth: true,
          pagePermCode: 'system.role.page',
        },
      },
      {
        path: 'sales/orders',
        name: 'sales.order.list',
        component: SalesOrderListView,
        meta: {
          title: '销售订单',
          requiresAuth: true,
          pagePermCode: 'sales.order.page',
        },
      },
      {
        path: 'inventory/transactions',
        name: 'inventory.txn.list',
        component: InventoryTxnListView,
        meta: {
          title: '库存事务',
          requiresAuth: true,
          pagePermCode: 'inventory.txn.page',
        },
      },
      {
        path: 'inventory/balances',
        name: 'inventory.balance.list',
        component: InventoryBalanceView,
        meta: {
          title: '库存余额',
          requiresAuth: true,
          pagePermCode: 'inventory.balance.page',
        },
      },
    ],
  },
]
