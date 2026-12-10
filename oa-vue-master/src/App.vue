<template>
  <div id="app">
    <router-view v-if="isRouterAlive"></router-view>
  </div>
</template>

<script>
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
      isRouterAlive: true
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

