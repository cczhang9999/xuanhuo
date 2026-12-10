<template>
  <div class="sidebar">
    <el-menu class="sidebar-el-menu" @open="handleOpen" :default-active="this.$route.meta.menuPath ? this.$route.meta.menuPath : this.$route.path" :collapse="collapse"
      background-color="#222831" text-color="#bebec0" :unique-opened="true" router>

      <template v-for="item in items">

        <!-- 存在子菜单 但不是外链菜单 -->
        <template v-if="item.children && item.url != 'Instructions'">
          <el-submenu :index="item.url" :key="item.id">
            <!-- 一级 -->
            <template slot="title">
              <svg-icon :icon-class="item.icon" style="margin-left:5px"></svg-icon>
              <span slot="title" style="margin-left:10px">{{ item.name }}</span>
            </template>
            <template v-for="subItem in item.children">
              <!-- 二级 -->
              <el-submenu v-if="subItem.children" :index="subItem.url" :key="subItem.id">
                <template slot="title">{{ subItem.name }}</template>
              </el-submenu>
              <el-menu-item v-else :index="subItem.url" :key="subItem.id">
                <svg-icon :icon-class="subItem.icon"></svg-icon>
                {{ subItem.name }}
                <el-tooltip class="item" effect="dark" content="点这里打开新窗口" placement="right-start">
                  <i style="position: absolute; top: 16px; right: 24px; width: 18px; height: 18px;" class="el-icon-eleme" @click.stop="openMenu(subItem.url)"></i>
                </el-tooltip>
              </el-menu-item>
            </template>
          </el-submenu>
        </template>

        <!-- 侧边栏外链 并且是外链菜单 -->
        <template v-if="item.children && item.url == 'Instructions'">
          <el-submenu :index="item.url" :key="item.id">
            <template slot="title">
              <svg-icon :icon-class="item.icon" style="margin-left:5px"></svg-icon>
              <span slot="title" style="margin-left:10px">{{ item.name }}</span>
            </template>
            <template v-for="subItem in item.children">
              <el-submenu v-if="subItem.children" @click="handleIndex(subItem.url)" :key="subItem.id">
                <template slot="title">{{ subItem.name }}</template>
              </el-submenu>
              <el-menu-item v-else @click="handleIndex(subItem.url)" :key="subItem.id">
                <svg-icon :icon-class="subItem.icon"></svg-icon>
                {{ subItem.name }}
              </el-menu-item>
            </template>
          </el-submenu>
        </template>

        <!-- 没有子菜单 -->
        <template v-if="!item.children">
          <el-menu-item :index="item.url" :key="item.id">
            <svg-icon :icon-class="item.icon" style="margin-left:5px"></svg-icon>
            <span slot="title" style="margin-left:10px">{{ item.name }}</span>
          </el-menu-item>
        </template>

      </template>
    </el-menu>
  </div>
</template>

<script>
import bus from "common/bus";
import { localDemoAuthEnabled } from "@/utils/localDemoAuth";

import loginTools from "@/utils/newLogin.js"; // 2022-06-30

export default {
  data() {
    return {
      collapse: false,
      currentPath: "",
      items: [],
    };
  },

  watch: {
    $route(to, from) {
      // console.log(` 11 route ...`);
      this.currentPath = to.path;
    },
  },

  computed: {
    onRoutes() {
      // console.log(` 12 onRoutes ...`);
      return this.$route.path;
    },
  },

  created() {
    /** 通过 Event Bus 进行组件间通信，来折叠侧边栏 */
    bus.$on("collapse", (msg) => {
      this.collapse = msg;
    });
    if (localDemoAuthEnabled) {
      this.getMenu();
    } else {
      this.updatedUser();
    }
  },
  methods: {
    handleIndex(url) {
      window.open(url);
    },
    handleOpen(key, keyPath) {
      // console.log(` 22 handleOpen ...`);

    },
    /** 获取最新用户数据 */
    updatedUser() {
      // console.log(` 23 updatedUser ...`);
      let self = this;
      // console.log(` loginData [${JSON.stringify(loginData)}]... `);
      // let loginData = loginTools.getLoginData(this);
      // sessionStorage.setItem("user", JSON.stringify(loginData));
      // self.getMenu();
      // 变更授权方式 200-06-30
      loginTools.getLoginData(this, (loginData)=>{
        sessionStorage.removeItem("ms_username");
        sessionStorage.removeItem("user");
        sessionStorage.setItem("ms_username", loginData.user.name);
        sessionStorage.setItem("user", JSON.stringify(loginData));
        self.getMenu();
      });
      // self.$get(self.baseURL + self.site.index).then((res) => {
      //   console.log(` updatedUser bak . [${JSON.stringify(res)}] ... `);
      //   sessionStorage.setItem("user", JSON.stringify(res.object));
      //   self.getMenu();
      // });
    },
    getMenu() {
      // console.log(` 24 getMenu ...`);
      let self = this;
      let menus = JSON.parse(sessionStorage.getItem('user')).menus;
      for (let i = 0; i < menus.length; i++) {
        // if (!menus[i].children) {
        //  console.log(`${menus[i].name}	${menus[i].id}`);
        // }
        if (menus[i].children && menus[i].children.length <= 0) {
          delete menus[i].children;
        } else {
          if (menus[i].children && menus[i].children.length) {
            for (let j = 0; j < menus[i].children.length; j++) {
              // console.log(`${menus[i].name}-${menus[i].children[j].name}	${menus[i].children[j].id}`);
              if (menus[i].children[j].children && menus[i].children[j].children.length <= 0) {
                delete menus[i].children[j].children;
              }
            }
          }
        }
        this.items.push(menus[i]);
      }
      this.items = menus;
    },
    /**
     * 新窗口打开菜单
     * add 2021-12-03
     */
    openMenu(url) {
      // console.log(` 25 open menu [${url}] ... `);
      let surl = window.location.protocol+"//"+window.location.host + url;
      if (this.$cPort) {
        surl += `?&port=${this.$cPort}`;
      }
      window.open(surl)
    },
  },
};
</script>

<style scoped>
.sidebar {
  position: absolute;
  left: 0;
  top: 0;
  bottom: 0;
  overflow-y: scroll;
  box-shadow: 2px 0 5px rgba(0,0,0,0.2);
}
.sidebar::-webkit-scrollbar {
  width: 0;
}
.sidebar-el-menu:not(.el-menu--collapse) {
  width: 210px;
}
.sidebar > ul {
  height: 100%;
}
.el-menu {
  border-right: 0;
}
.el-menu-item.is-active {
  color: #ffffff !important;
  background-color: #00adb5 !important;
}
.el-menu-item.is-active.svg-icon {
  fill: #ffffff !important;
}
</style>
