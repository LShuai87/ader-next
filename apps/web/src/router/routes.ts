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
      description: '统一组织身份、账号密码登录与权限快照初始化入口。',
      requiresAuth: false,
      hiddenInTabs: true,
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
          description: 'Week 1 的登录后首页，承载当前会话上下文、快捷入口和验收引导。',
          requiresAuth: true,
          pageType: 'workspace',
          domainKey: 'dashboard',
          navKey: 'menu.dashboard.home',
          breadcrumb: ['工作台'],
          pagePermCode: 'dashboard.home.page',
        },
      },
      {
        path: 'system/roles',
        name: 'system.role.list',
        component: RoleListView,
        meta: {
          title: '角色管理',
          description: '用于验证系统管理菜单、页面权限和动作权限差异的列表页容器。',
          requiresAuth: true,
          pageType: 'list',
          domainKey: 'system',
          navKey: 'menu.system.roles',
          breadcrumb: ['系统管理', '角色管理'],
          pagePermCode: 'system.role.page',
        },
      },
      {
        path: 'sales/orders',
        name: 'sales.order.list',
        component: SalesOrderListView,
        meta: {
          title: '销售订单',
          description: '销售域的 Week 1 占位列表页，用于验证菜单、页面与导出能力。',
          requiresAuth: true,
          pageType: 'list',
          domainKey: 'sales',
          navKey: 'menu.sales.orders',
          breadcrumb: ['销售', '销售订单'],
          pagePermCode: 'sales.order.page',
        },
      },
      {
        path: 'inventory/transactions',
        name: 'inventory.txn.list',
        component: InventoryTxnListView,
        meta: {
          title: '库存事务',
          description: '库存域的事务列表占位页，用于验证事务入口与动作权限差异。',
          requiresAuth: true,
          pageType: 'list',
          domainKey: 'inventory',
          navKey: 'menu.inventory.txns',
          breadcrumb: ['库存', '库存事务'],
          pagePermCode: 'inventory.txn.page',
        },
      },
      {
        path: 'inventory/balances',
        name: 'inventory.balance.list',
        component: InventoryBalanceView,
        meta: {
          title: '库存余额',
          description: '库存余额查询的 Week 1 列表容器，占位验证页面与导出权限。',
          requiresAuth: true,
          pageType: 'list',
          domainKey: 'inventory',
          navKey: 'menu.inventory.balance',
          breadcrumb: ['库存', '库存余额'],
          pagePermCode: 'inventory.balance.page',
        },
      },
    ],
  },
]
