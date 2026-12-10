<template>
  <section class="app-wrapper">
    <Sidebar></Sidebar>
    <section class="app-main" :class="{ 'app-collapse': collapse }">
      <Header></Header>
      <!-- <Navbar></Navbar> -->
      <div class="app-content">
        <transition name="fade-transform" mode="out-in">
          <keep-alive :include="tagsList">
            <router-view />
          </keep-alive>
        </transition>
      </div>
    </section>
  </section>
</template>

<script>
import Header from "./Header";
import Sidebar from "./Sidebar";
import Navbar from "./Navbar";
import bus from "./bus";
export default {
  name: "AppMain",
  data() {
    return {
      tagsList: [],
      collapse: false,
    };
  },
  components: {
    Header,
    Sidebar,
    Navbar,
  },
  created() {
    bus.$on("collapse", (msg) => {
      this.collapse = msg;
    });
    /** 只有在标签页列表里的页面才使用keep-alive，即关闭标签之后就不保存到内存中了。 */
    bus.$on("tags", (msg) => {
      let arr = [];
      for (let i = 0, len = msg.length; i < len; i++) {
        msg[i].name && arr.push(msg[i].name);
      }
      this.tagsList = arr;
    });
  },
};
</script>

<style lang="scss" scoped>
@import "~@/styles/mixin.scss";
@import "~@/styles/variables.scss";

.app-main {
  position: absolute;
  left: 210px;
  right: 0;
  top: 0;
  bottom: 0;
  transition: left 0.3s ease-in-out;
}

.app-collapse {
  left: 64px;
}

.app-content {
  width: auto;
  height: calc(100% - 50px);
  padding: 10px;
  overflow-y: scroll;
  -webkit-box-sizing: border-box;
  box-sizing: border-box;
}
</style>
