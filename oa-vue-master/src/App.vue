<template>
  <div id="app">
    <div v-if="localDemoAuthEnabled" class="local-demo-badge">本地演示模式</div>
    <router-view v-if="isRouterAlive"></router-view>
  </div>
</template>

<script>
import { localDemoAuthEnabled } from "@/utils/localDemoAuth";

// import DevicePixelRatio from './utils/devicePixelRatio';
export default {
  name: "App",
  provide() {
    return {
      reload: this.reload
    };
  },
  data() {
    return {
      isRouterAlive: true,
      localDemoAuthEnabled,
    };
  },
  created() {
    const { protocol, hostname } = window.location
    const parts = hostname.split('.')
    const tenant = parts[1]
    
    console.log(protocol,hostname,parts,tenant,'host====')
    // new DevicePixelRatio().init();
	},
  methods: {
    reload() {
      this.isRouterAlive = false;
      this.$nextTick(function () {
        this.isRouterAlive = true;
      });
    }
  }
};
</script>

<style>
.local-demo-badge {
  position: fixed;
  top: 10px;
  right: 16px;
  z-index: 3000;
  padding: 5px 10px;
  border-radius: 4px;
  background: #fff3cd;
  color: #856404;
  font-size: 12px;
  pointer-events: none;
}
</style>

