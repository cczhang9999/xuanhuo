<template>
  <!-- <transition
    name="dialog-fade"
    @after-enter="afterEnter"
    @after-leave="afterLeave"> -->
    <div
      v-show="visible"
      class="el-dialog__wrapper"
      @click.self="handleWrapperClick">
      <div v-if="mask" class="mask-modal" style="z-index:1000;" @click="handleClose"></div>
      <div
        role="dialog"
        :key="key"
        aria-modal="true"
        :aria-label="title || 'dialog'"
        :class="['el-dialog', { 'is-fullscreen': fullscreen, 'el-dialog--center': center }, customClass]"
        ref="dialog"
        :style="style" style="z-index:3000;">
        <div class="el-dialog__header">
          <slot name="title">
            <span class="el-dialog__title">{{ title }}</span>
          </slot>
          <button
            type="button"
            class="el-dialog__headerbtn"
            aria-label="Close"
            v-if="showClose"
            @click="handleClose">
            <i class="el-dialog__close el-icon el-icon-close"></i>
          </button>
        </div>
        <!-- <div class="el-dialog__body" v-if="rendered"><slot></slot></div> -->
        <div class="el-dialog__body"><slot></slot></div>
        <div class="el-dialog__footer" v-if="$slots.footer">
          <slot name="footer"></slot>
        </div>
      </div>
    </div>
  <!-- </transition> -->
</template>

<script>
  export default {
    name: 'NewDialog',

    props: {
      mask: {
        type: Boolean,
        default: true,
      },

      visible: {
        type: Boolean,
        default: false,
      },

      title: {
        type: String,
        default: ''
      },

      modal: {
        type: Boolean,
        default: true
      },

      modalAppendToBody: {
        type: Boolean,
        default: true
      },

      appendToBody: {
        type: Boolean,
        default: false
      },

      lockScroll: {
        type: Boolean,
        default: true
      },

      closeOnClickModal: {
        type: Boolean,
        default: true
      },

      closeOnPressEscape: {
        type: Boolean,
        default: true
      },

      showClose: {
        type: Boolean,
        default: true
      },

      width: String,

      fullscreen: Boolean,

      customClass: {
        type: String,
        default: ''
      },

      top: {
        type: String,
        default: '15vh'
      },
      beforeClose: Function,
      center: {
        type: Boolean,
        default: false
      },

      destroyOnClose: Boolean
    },

    data() {
      return {
        closed: false,
        key: 0,
        // visible: false,
        // rendered: false,
      };
    },

    watch: {
      visible(val) {
        // console.log(` dialog component -> watch visible [${val}] [${this.$moment(new Date()).format("YYYY-MM-DD HH:mm:ss SSS")}]...`);
        if (val) {
          this.closed = false;
          this.$emit('open');
          this.$el.addEventListener('scroll', this.updatePopper);
          // this.$nextTick(() => {
          //   this.$refs.dialog.scrollTop = 0;
          // });
          if (this.appendToBody) {
            document.body.appendChild(this.$el);
          }
        } else {
          this.$el.removeEventListener('scroll', this.updatePopper);
          if (!this.closed) this.$emit('close');
          if (this.destroyOnClose) {
            this.$nextTick(() => {
              this.key++;
            });
          }
        }
      }
    },

    computed: {
      style() {
        // console.log(` dialog component -> computed style [${this.$moment(new Date()).format("YYYY-MM-DD HH:mm:ss SSS")}]...`);
        let style = {};
        if (!this.fullscreen) {
          style.marginTop = this.top;
          if (this.width) {
            style.width = this.width;
          }
        }
        return style;
      }
    },

    methods: {
      getMigratingConfig() {
        // console.log(` dialog component -> getMigratingConfig [${this.$moment(new Date()).format("YYYY-MM-DD HH:mm:ss SSS")}]...`);
        return {
          props: {
            'size': 'size is removed.'
          }
        };
      },
      handleWrapperClick() {
        // console.log(` dialog component -> handleWrapperClick [${this.$moment(new Date()).format("YYYY-MM-DD HH:mm:ss SSS")}]...`);
        if (!this.closeOnClickModal) return;
        this.handleClose();
      },
      handleClose() {
        // console.log(` dialog component -> handleClose [${this.$moment(new Date()).format("YYYY-MM-DD HH:mm:ss SSS")}]...`);
        if (typeof this.beforeClose === 'function') {
          this.beforeClose(this.hide);
        } else {
          this.hide();
        }
      },
      hide(cancel) {
        // console.log(` dialog component -> hide [${cancel}] [${this.$moment(new Date()).format("YYYY-MM-DD HH:mm:ss SSS")}]...`);
        if (cancel !== false) {
          this.$emit('update:visible', false);
          this.$emit('close');
          this.closed = true;
        }
      },
      updatePopper() {
        // console.log(` dialog component -> updatePopper [${this.$moment(new Date()).format("YYYY-MM-DD HH:mm:ss SSS")}]...`);
        this.broadcast('ElSelectDropdown', 'updatePopper');
        this.broadcast('ElDropdownMenu', 'updatePopper');
      },
      // afterEnter() {
      //   console.log(` dialog component -> afterEnter [${this.$moment(new Date()).format("YYYY-MM-DD HH:mm:ss SSS")}]...`);
      //   this.$emit('opened');
      //   this.rendered = true;
      // },
      // afterLeave() {
      //   console.log(` dialog component -> afterLeave [${this.$moment(new Date()).format("YYYY-MM-DD HH:mm:ss SSS")}]...`);
      //   this.rendered = false;
      //   this.$emit('closed');
      // }
    },

    mounted() {
      if (this.visible) {
        // this.rendered = true;
        // this.open();
        if (this.appendToBody) {
          document.body.appendChild(this.$el);
        }
      }
      this.$emit('opened');
      // this.rendered = true;
    },

    destroyed() {
      // if appendToBody is true, remove DOM node after destroy
      // this.rendered = false;
      this.$emit('closed');
      if (this.appendToBody && this.$el && this.$el.parentNode) {
        this.$el.parentNode.removeChild(this.$el);
      }
    }
  };
</script>

<!-- <style scoped> -->
<style>
.mask-modal {
  position: fixed;
  left: 0;
  top: 0;
  width: 100%;
  height: 100%;
  opacity: 0.5;
  background: #000;
}
</style>
