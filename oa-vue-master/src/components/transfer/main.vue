<template>
	<div class="el-transfer">
		<template v-if="panel1Init">
			<transfer-panel
			v-bind="$props"
			ref="leftPanel"
			:data="sourceData"
			:title="titles[0] || '列表 1'"
			:default-checked="leftDefaultChecked"
			:placeholder="filterPlaceholder || '请输入搜索内容'"
			:max="max"
			:selectCount="targetData.length"
			@checked-change="onSourceCheckedChange">
				<slot name="left-footer"></slot>
			</transfer-panel>
			<template v-if="showPanel(2)"></template>
		</template>
		<div class="el-transfer__buttons" style="display: inline-flex;flex-flow: column;justify-content:center;">
			<el-button
			type="primary"
			:class="['el-transfer__button', hasButtonTexts ? 'is-with-texts' : '']"
			@click.native="addToLeft"
			:disabled="rightChecked.length === 0">
				<i class="el-icon-arrow-left"></i>
				<span v-if="buttonTexts[0] !== undefined">{{ buttonTexts[0] }}</span>
			</el-button>
			<el-button
			type="primary"
			:class="['el-transfer__button', hasButtonTexts ? 'is-with-texts' : '']"
			@click.native="addToRight"
			:disabled="leftChecked.length === 0">
				<span v-if="buttonTexts[1] !== undefined">{{ buttonTexts[1] }}</span>
				<i class="el-icon-arrow-right"></i>
			</el-button>
			<!-- <template v-if="showPanel(3)"></template> -->
		</div>
		<template v-if="panel2Init">
			<transfer-panel
			v-bind="$props"
			ref="rightPanel"
			:data="targetData"
			:title="titles[1] || '列表 2'"
			:default-checked="rightDefaultChecked"
			:placeholder="filterPlaceholder || '请输入搜索内容'"
			:max="-1"
			:selectCount="0"
			@checked-change="onTargetCheckedChange">
				<slot name="right-footer"></slot>
			</transfer-panel>
		</template>
		<template v-if="showPanel(1)"></template>
	</div>
</template>

<script>
  import TransferPanel from './transfer-panel.vue';

  export default {
    name: 'NewTransfer',

    components: {
      TransferPanel,
    },

    props: {
      data: {
        type: Array,
        default() {
          return [];
        }
      },
      titles: {
        type: Array,
        default() {
          return [];
        }
      },
      buttonTexts: {
        type: Array,
        default() {
          return [];
        }
      },
      filterPlaceholder: {
        type: String,
        default: ''
      },
      filterMethod: Function,
      leftDefaultChecked: {
        type: Array,
        default() {
          return [];
        }
      },
      rightDefaultChecked: {
        type: Array,
        default() {
          return [];
        }
      },
      renderContent: Function,
      value: {
        type: Array,
        default() {
          return [];
        }
      },
      format: {
        type: Object,
        default() {
          return {};
        }
      },
      filterable: Boolean,
      props: {
        type: Object,
        default() {
          return {
            label: 'label',
            key: 'key',
            disabled: 'disabled'
          };
        }
      },
      targetOrder: {
        type: String,
        default: 'original'
      },
      max: {
        type: Number,
        default: -1,
      }
    },

    data() {
      return {
        leftChecked: [],
        rightChecked: [],
        panel1Init: false,
        panel2Init: false,
      };
    },

    computed: {
      dataObj() {
        const key = this.props.key;
        return this.data.reduce((o, cur) => (o[cur[key]] = cur) && o, {});
      },
  
      sourceData() {
        return this.data.filter(item => this.value.indexOf(item[this.props.key]) === -1);
      },

      targetData() {
        if (this.targetOrder === 'original') {
          return this.data.filter(item => this.value.indexOf(item[this.props.key]) > -1);
        } else {
          return this.value.reduce((arr, cur) => {
            const val = this.dataObj[cur];
            if (val) {
              arr.push(val);
            }
            return arr;
          }, []);
        }
      },

      hasButtonTexts() {
        return this.buttonTexts.length === 2;
      }
    }, // computed

    // watch: {
    //   value(val) {
    //     this.dispatch('ElFormItem', 'el.form.change', val);
    //   }
    // },

	mounted() {
		// console.log(` > in trans-main 00 mounted`);
		// this.showPanel(11);
	}, // mounted

	methods: {
		showPanel(val) {
			// console.log(` > in trans-main 31 showPanel .. [${val}] [${this.$moment(new Date()).format("YYYY-MM-DD HH:mm:ss SSS")}]..`);
			const that = this;
			setTimeout(() => {
				that[`panel${val}Init`] = true;
			}, 10);
			return false;
		}, // showPanel
		getMigratingConfig() {
			// console.log(` > in trans-main 32 getMigratingConfig .. [${this.$moment(new Date()).format("YYYY-MM-DD HH:mm:ss SSS")}]..`);
			return {
				props: {
				'footer-format': 'footer-format is renamed to format.'
				}
			};
		},

		onSourceCheckedChange(val, movedKeys) {
			// console.log(` > in trans-main 33 onSourceCheckedChange .. [${val}] [${this.$moment(new Date()).format("YYYY-MM-DD HH:mm:ss SSS")}]..`);
			if (this.max > 0) {
				// 存在可选数量限制
				let rSel = val.length;
				let sel = this.rightChecked.length;
				if (rSel + sel > this.max) {
					// 已经超过限制
        				// this.$message.error(`最多只能选择：${this.max}个`);
					return;
				}
			}
			// console.log(' countinue tu ... ');
			this.leftChecked = val;
			if (movedKeys === undefined) return;
			this.$emit('left-check-change', val, movedKeys);
		},

		onTargetCheckedChange(val, movedKeys) {
			// console.log(` > in trans-main 34 onTargetCheckedChange .. [${val}] [${this.$moment(new Date()).format("YYYY-MM-DD HH:mm:ss SSS")}]..`);
			this.rightChecked = val;
			if (movedKeys === undefined) return;
			this.$emit('right-check-change', val, movedKeys);
		},

		addToLeft() {
			// console.log(` > in trans-main 35 addToLeft .. [${this.$moment(new Date()).format("YYYY-MM-DD HH:mm:ss SSS")}]..`);
			let currentValue = this.value.slice();
			this.rightChecked.forEach(item => {
				const index = currentValue.indexOf(item);
				if (index > -1) {
				currentValue.splice(index, 1);
				}
			});
			this.$emit('input', currentValue);
			this.$emit('change', currentValue, 'left', this.rightChecked);
		},

		addToRight() {
			// console.log(` > in trans-main 36 addToRight .. [${this.$moment(new Date()).format("YYYY-MM-DD HH:mm:ss SSS")}]..`);
			let currentValue = this.value.slice();
			const itemsToBeMoved = [];
			const key = this.props.key;
			this.data.forEach(item => {
				const itemKey = item[key];
				if (
				this.leftChecked.indexOf(itemKey) > -1 &&
				this.value.indexOf(itemKey) === -1
				) {
				itemsToBeMoved.push(itemKey);
				}
			});
			currentValue = this.targetOrder === 'unshift'
				? itemsToBeMoved.concat(currentValue)
				: currentValue.concat(itemsToBeMoved);
			this.$emit('input', currentValue);
			this.$emit('change', currentValue, 'right', this.leftChecked);
		},

		clearQuery(which) {
			// console.log(` > in trans-main 37 clearQuery .. [${this.$moment(new Date()).format("YYYY-MM-DD HH:mm:ss SSS")}]..`);
			if (which === 'left') {
				this.$refs.leftPanel.query = '';
			} else if (which === 'right') {
				this.$refs.rightPanel.query = '';
			}
		}
	}, // methods
};
</script>
