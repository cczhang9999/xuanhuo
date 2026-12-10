function fromDataRendering(e) {
  let type = e.type
  let a = {}
  switch (type) {
    case 'string':
      a = {
        type: "input",
        title: e.name,
        //label名称
        field: e.id,
        //字段名称
        value: e.default,
        //input值,
        props: {
          "type": "text",
          //输入框类型，可选值为 text、password、textarea、url、email、date
          "clearable": true,
          //是否显示清空按钮
          "disabled": false,
          //设置输入框为禁用状态
          "readonly": false,
          //设置输入框为只读
          "rows": 4,
          //文本域默认行数，仅在 textarea 类型下有效
          "autosize": false,
          //自适应内容高度，仅在 textarea 类型下有效，可传入对象，如 { minRows: 2, maxRows: 6 }
          "number": false,
          //将用户的输入转换为 Number 类型
          "autofocus": false,
          //自动获取焦点
          "autocomplete": "off",
          //原生的自动完成功能，可选值为 off 和 on
          "placeholder": e.expression,
          //占位文本
          "size": "small",
          //输入框尺寸，可选值为large、small、default或者不设置,
          "spellcheck": false,
          //原生的 spellcheck 属性
          "required": false,
        },
        validate: [{
          required: e.required,
          message: e.expression
        }, ],
      }

      break;
    case 'date':
      a = {
        type: "DatePicker",
        field: e.id,
        title: e.name,
        value: e.default,
        props: {
          "type": "datetime",
          "format": "yyyy-MM-dd HH:mm:ss",
          "placeholder": "",
          "size": "small",
        },
        validate: [{
          required: e.required,
          message: e.expression
        }]
      }
      break;
    case 'textarea':
      a = {
        type: "input",
        title: e.name,
        //label名称
        field: e.id,
        //字段名称
        value: e.default,
        //input值,
        props: {
          "type": "textarea",
          //输入框类型，可选值为 text、password、textarea、url、email、date
          // "rows": 4,
          //文本域默认行数，仅在 textarea 类型下有效
          "autosize": {
            minRows: 2
          },
          //自适应内容高度，仅在 textarea 类型下有效，可传入对象，如 { minRows: 2, maxRows: 6 }
          "placeholder": e.expression,
          //占位文本
          "size": "small",
          spellcheck:"false"
          //输入框尺寸，可选值为large、small、default或者不设置,
        },
        validate: [{
          required: e.required,
          message: e.expression
        }],
      }
      break;
    case 'long':
      a = {
        type: "InputNumber",
        field: e.id,
        title: e.name,
        value: e.default,
        props: {
          "size": "small",
        },
        validate: [{
          required: e.required,
          message: e.expression
        }],
      }
      break;
    case 'enum':
      let options = []
      for (let k in e.enumValues) {
        options.push({
          label: e.enumValues[k],
          value: e.enumValues[k]
        })
      }
      a = {
        type: "select",
        field: e.id,
        title: e.name,
        value: e.default,
        props: {
          "multiple": false,
          //是否支持多选
          "clearable": false,
          //是否可以清空选项，只在单选时有效
          "size": "small",
          //选择框大小，可选值为large、small、default或者不填
          // "placeholder": "请选择",
          //选择框默认文字

          "placement": "bottom",
          //弹窗的展开方向，可选值为 bottom 和 top

        },
        options: options
      }
      break;
    case 'boolean':
      a = {
        type: "switch",
        field: e.id,
        title: e.name,
        value: e.default?e.default:false,
        props: {
          "size": "small",
          activeValue: true,
          inactiveValue: false,
        },
        validate: [{
          required: e.required,
          message: e.expression
        }],
      }
      break;
  }
  return a
}

export {
  fromDataRendering
}