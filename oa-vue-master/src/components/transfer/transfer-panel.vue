<template>
  <div class="el-transfer-panel">
    <p class="el-transfer-panel__header">
      <el-checkbox
        v-if="max <= 0 || (data.length + selectCount) < max"
        v-model="allChecked"
        @change="handleAllCheckedChange"
        :indeterminate="isIndeterminate">
        {{ title }}
        <span>{{ checkedSummary }}</span>
      </el-checkbox>
      <label v-else class="el-checkbox"><!--  2021-12-05 -->
        <span class="el-checkbox__input" style="height:14px;width:14px;"></span>
        <span class="el-checkbox__label">
          {{ title }}
          <span>{{ checkedSummary }}</span>
        </span>
      </label>
    </p>
    
    <div :class="['el-transfer-panel__body', hasFooter ? 'is-with-footer' : '']">
      <el-input
        class="el-transfer-panel__filter"
        v-model="query"
        size="small"
        :placeholder="placeholder"
        @mouseenter.native="inputHover = true"
        @mouseleave.native="inputHover = false"
        v-if="filterable">
        <i slot="prefix"
          :class="['el-input__icon', 'el-icon-' + inputIcon]"
          @click="clearQuery"
        ></i>
      </el-input>
      <el-checkbox-group
        v-model="checked"
        @change="changeChecked"
        v-show="!hasNoMatch && data.length > 0"
        :class="{ 'is-filterable': filterable }"
        class="el-transfer-panel__list"
        :ref="'tf_panel_' + pid">
        <!-- :disabled="item[disabledProp]" -->
        <template v-for="(item, fdInd) in filteredData">
          <el-checkbox
            v-if="fdInd >= eleData.showMin && fdInd < eleData.showMax"
            class="el-transfer-panel__item"
            :label="item[cProps.key]"
            :key="fdInd"
            >
            <option-content :option="item"></option-content>
          </el-checkbox>
          <label v-else class="el-checkbox el-transfer-panel__item" :key="fdInd">
            <span class="el-checkbox__label">{{fdInd}}</span>
          </label>
        </template>
      </el-checkbox-group>
      <p
        class="el-transfer-panel__empty"
        v-show="hasNoMatch">无匹配数据</p>
      <p
        class="el-transfer-panel__empty"
        v-show="data.length === 0 && !hasNoMatch">暂无数据</p>
    </div>
    <p class="el-transfer-panel__footer" v-if="hasFooter">
      <slot></slot>
    </p>
  </div>
</template>

<script>

  export default {

    name: 'TransferPanel',

    componentName: 'TransferPanel',

    components: {
      // ElCheckboxGroup,
      // ElCheckbox,
      // ElInput,
      OptionContent: {
        props: {
          option: Object
        },
        render(h) {
          const getParent = vm => {
            if (vm.$options.componentName === 'TransferPanel') {
              return vm;
            } else if (vm.$parent) {
              return getParent(vm.$parent);
            } else {
              return vm;
            }
          };
          const panel = getParent(this);
          const transfer = panel.$parent || panel;
          return panel.renderContent
            ? panel.renderContent(h, this.option)
            : transfer.$scopedSlots.default
              ? transfer.$scopedSlots.default({ option: this.option })
              // : <span>{ this.option[panel.labelProp] || this.option[panel.keyProp] }</span>;
              : <span>{ this.option[panel.cProps.label] || this.option[panel.cProps.key] }</span>;
        }
      }
    },

    props: {
      data: {
        type: Array,
        default() {
          return [];
        }
      },
      max: { // 可以被选择的最大数量 2021-12-05
        type: Number,
      },
      selectCount: { // 已经选择的数量 2021-12-05
        type: Number,
      },
      renderContent: Function,
      placeholder: String,
      title: String,
      filterable: Boolean,
      format: Object,
      filterMethod: Function,
      defaultChecked: Array,
      props: Object
    },

    data() {
      return {
        pid: parseInt(Math.random() * 10000) + '',
        checked: [],
        oldChecked: undefined, // 前一次的列表 2021-12-05
        allChecked: false,
        query: '',
        inputHover: false,
        checkChangeByUser: true,
        cProps: {
          label: 'label',
          key: 'key',
          disabled: 'disabled',
          chk: false,
        }, // 为了效率新增
        eleData: { // 元素数据
          lineHeight: 30, // 单一数据高
          panelHeight: 0, // 窗体高
          panelScroll: 0, // 窗体当前滚动条
          showMin: 0, // 最小显示元素索引
          showMax: 20, // 最大显示元素索引
        }, // eleData
      };
    },

    watch: {
      checked(val, oldVal) {
        // console.log(' in watch checked  ... old ... ', JSON.stringify(oldVal));
        if (this.oldChecked) { // 2021-12-05
          // 还原过来的
          this.oldChecked = undefined;
          return;
        }
        if (this.max > 0 && (val.length + this.selectCount > this.max)) { // 2021-12-05
          // 已经超过限制
          // 这时这里不需要操作，只需要等通过被触发方法，回掉，修改回原数据
          this.oldChecked = oldVal;
          this.$message.error(`最多只能选择：${this.max}个`);
          return;
        }
        this.updateAllChecked();
        if (this.checkChangeByUser) {
          const movedKeys = val.concat(oldVal)
            .filter(v => val.indexOf(v) === -1 || oldVal.indexOf(v) === -1);
          this.$emit('checked-change', val, movedKeys);
        } else {
          this.$emit('checked-change', val);
          this.checkChangeByUser = true;
        }
      },

      data() {
        // console.log(` >>> in transfer-panel 12 watch data ...`);
        const checked = [];
        const filteredDataKeys = this.filteredData.map(item => item[this.cProps.key]);
        this.checked.forEach(item => {
          if (filteredDataKeys.indexOf(item) > -1) {
            checked.push(item);
          }
        });
        this.checkChangeByUser = false;
        this.checked = checked;
      },

      // checkableData() {
      //   this.updateAllChecked();
      // },

      defaultChecked: {
        immediate: true,
        handler(val, oldVal) {
          if (oldVal && val.length === oldVal.length &&
            val.every(item => oldVal.indexOf(item) > -1)) return;
          const checked = [];
          const checkableDataKeys = this.checkableData.map(item => item[this.cProps.key]);
          val.forEach(item => {
            if (checkableDataKeys.indexOf(item) > -1) {
              checked.push(item);
            }
          });
          this.checkChangeByUser = false;
          this.checked = checked;
        }
      }
    },

    computed: {
      filteredData() {
        // console.log(` >>> in transfer-panel 21 filteredData [${this.$moment(new Date()).format("YYYY-MM-DD HH:mm:ss SSS")}]...`);
        return this.data.filter(item => {
          if (typeof this.filterMethod === 'function') {
            return this.filterMethod(this.query, item);
          } else {
            const label = item[this.cProps.label] || (item[this.cProps.key] && item[this.cProps.key].toString()) || '-';
            return label.toLowerCase().indexOf(this.query.toLowerCase()) > -1;
          }
        });
      },

      checkableData() {
        // console.log(` >>> in transfer-panel 22 checkableData [${this.$moment(new Date()).format("YYYY-MM-DD HH:mm:ss SSS")}]...`);
        return this.filteredData.filter(item => !item[this.disabledProp]);
      },

      checkedSummary() {
        // console.log(` >>> in transfer-panel 23 checkedSummary [${this.$moment(new Date()).format("YYYY-MM-DD HH:mm:ss SSS")}]...`);
        const checkedLength = this.checked.length;
        const dataLength = this.data.length;
        const { noChecked, hasChecked } = this.format;
        if (noChecked && hasChecked) {
          return checkedLength > 0
            ? hasChecked.replace(/\${checked}/g, checkedLength).replace(/\${total}/g, dataLength)
            : noChecked.replace(/\${total}/g, dataLength);
        } else {
          return `${ checkedLength }/${ dataLength }`;
        }
      },

      isIndeterminate() {
        // console.log(` >>> in transfer-panel 24 isIndeterminate [${this.$moment(new Date()).format("YYYY-MM-DD HH:mm:ss SSS")}]...`);
        const checkedLength = this.checked.length;
        return checkedLength > 0 && checkedLength < this.checkableData.length;
      },

      hasNoMatch() {
        // console.log(` >>> in transfer-panel 25 hasNoMatch [${this.$moment(new Date()).format("YYYY-MM-DD HH:mm:ss SSS")}]...`);
        return this.query.length > 0 && this.filteredData.length === 0;
      },

      inputIcon() {
        // console.log(` >>> in transfer-panel 26 inputIcon [${this.$moment(new Date()).format("YYYY-MM-DD HH:mm:ss SSS")}]...`);
        return this.query.length > 0 && this.inputHover
          ? 'circle-close'
          : 'search';
      },

      // labelProp() {
      //   return this.props.label || 'label';
      // },

      // keyProp() {
      //   return this.props.key || 'key';
      // },

      disabledProp() {
        // console.log(` >>> in transfer-panel 27 disabledProp [${this.$moment(new Date()).format("YYYY-MM-DD HH:mm:ss SSS")}]...`);
        return this.props.disabled || 'disabled';
      },

      hasFooter() {
        // console.log(` >>> in transfer-panel 28 hasFooter [${this.$moment(new Date()).format("YYYY-MM-DD HH:mm:ss SSS")}]...`);
        return !!this.$slots.default;
      }
    },

  
    mounted() {
      // console.log(` >>> in transfer-panel [${this.pid}] mounted [${this.$moment(new Date()).format("YYYY-MM-DD HH:mm:ss SSS")}]... `, this.cProps);
      let props = { ...this.props };
      if (!props) {
        props = {
          label: 'label',
          key: 'key',
          disabled: 'disabled',
        };
      } else {
        if (!props.label) {
          props.label = 'label';
        }
        if (!props.key) {
          props.key = 'key';
        }
        if (!props.disabled) {
          props.disabled = 'disabled';
        }
      }
      this.cProps = props;
      // this.pageInit = true;
      // console.log('out mounted ... ', this.cProps);
      let tpEle = this.$refs['tf_panel_' + this.pid];
      // console.log(`tpEle ... `, tpEle);
      // console.log(`tpEle ... `, tpEle);
      if (tpEle && tpEle.$el) {
        this.eleData.panelHeight = tpEle.$el.getBoundingClientRect().height;
        this.eleData.showMin = 0;
        let max = this.eleData.showMin + parseInt(this.eleData.panelHeight * 2 / this.eleData.lineHeight) + 1;
        this.eleData.showMax = max < 30 ? 30 : max;
        tpEle.$el.addEventListener('scroll', this.panelScroll, true);
      }
    }, // mounted
    beforeDestroy() {
      // console.log(` >>> in transfer-panel [${this.pid}] beforeDestroy [${this.$moment(new Date()).format("YYYY-MM-DD HH:mm:ss SSS")}]... `, this.cProps);
      let tpEle = this.$refs['tf_panel_' + this.pid];
      // console.log(`tpEle ... `, tpEle);
      if (tpEle && tpEle.$el) {
        tpEle.$el.removeEventListener('scroll', this.panelScroll, true);
      }
    }, // beforeDestroy 

    methods: {
      /**
       * 变更事件，为了多选的数据还原
       * add 2021-12-05
       */
      changeChecked (val) {
        // console.log(` in changeChecked ...`, JSON.stringify(val));
        if (this.oldChecked) {
          this.checked = this.oldChecked;
        }
      }, // changeChecked
      /**
       * 框中内容滚动
       */
      panelScroll (e) {
        // console.log(` >>> in transfer-panel 34 panelScroll  ... `);
        const ele = e.target;
        // console.log(' getBoundingClientRect .. ', ele.getBoundingClientRect());
        // console.log(' scrollTop .. ', ele.scrollTop);
        
        this.eleData.panelHeight = ele.getBoundingClientRect().height;
        this.eleData.panelScroll = ele.scrollTop;
        
        this.eleData.showMin = ele.scrollTop / this.eleData.lineHeight - 1;
        let max = this.eleData.showMin + parseInt(this.eleData.panelHeight * 2 / this.eleData.lineHeight) + 1;
        this.eleData.showMax = max < 10 ? 10 : max;

        // console.log(`show [${this.eleData.panelScroll}-->${this.eleData.panelHeight}] min : max -- [${this.eleData.showMin}:${this.eleData.showMax}][${this.eleData.showMax - this.eleData.showMin}]`);

        // console.log(' getClientRects .. ', ele.getClientRects());
        // console.log(' getComputedStyle .. ', ele.getComputedStyle());

      }, // panelScroll

      updateAllChecked() {
        // console.log(` >>> in transfer-panel 34 updateAllChecked [${this.$moment(new Date()).format("YYYY-MM-DD HH:mm:ss SSS")}]...`);
        const checkableDataKeys = this.checkableData.map(item => item[this.cProps.key]);
        this.allChecked = checkableDataKeys.length > 0 &&
          checkableDataKeys.every(item => this.checked.indexOf(item) > -1);
      },

      handleAllCheckedChange(value) {
        // console.log(` >>> in transfer-panel 35 handleAllCheckedChange [${this.$moment(new Date()).format("YYYY-MM-DD HH:mm:ss SSS")}]...`);
        this.checked = value
          ? this.checkableData.map(item => item[this.cProps.key])
          : [];
      },

      clearQuery() {
        if (this.inputIcon === 'circle-close') {
          this.query = '';
        }
      }
    }
  };
</script>
