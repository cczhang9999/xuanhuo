<template>
  <div class="dynamic-form" :style="style">
    <el-form v-if="_value" ref="dynamic-form" :model="_value">
      <div v-if="tips && tips.hasRollback" style="text-align:center;vertical-align:middle;font-size:14px;color:#ff4d4f;font-weight:700;">
        <!-- 当前唯一，先写死 2021-12-10 -->
        {{tips.hasRollback}}
      </div>
      <div v-for="(descriptor, key) in descriptors" :key="key">
        <el-form-item v-if="descriptor.type == 'upload'" :label="descriptor.label" class="dynamic-form-item" :required="descriptor.required" labelWidth="156px">
          <!-- <el-upload class="upload-demo" :headers="Authorization" action="file/upload" :on-success="onChangePreview"
            drag multiple :limit="10">
            <i class="el-icon-upload"></i>
            <div class="el-upload__text">
              将文件拖到此处，或<em>点击上传</em>
            </div>
          </el-upload> -->
          <el-upload class="upload-demo" :headers="Authorization" action="file/multiUpload" :auto-upload="false"
            :http-request="uploadFile" drag multiple :limit="10" ref="upload" :on-change="handleUploadChang"
            :on-remove="handleUploadRemove">
            <i class="el-icon-upload"></i>
            <div class="el-upload__text">
              <p style="color:#fb6340;">请注意：文件名称不要使用英文逗号</p>
            </div>
          </el-upload>
          <!-- <el-button type="success" size="mini" icon="el-icon-upload2" @click="handleUpload">上传至服务器</el-button> -->
        </el-form-item>
        <dynamic-form-item v-else v-model="_value[key]" :key="key" :lang="lang" :label="String(findTypeDescriptor(descriptor).label || key)" :prop="key" :label-width="labelWidth" :descriptor="descriptor" :language="language" :size="size" :background-color="backgroundColor" :bg-color-offset="bgColorOffset" @specialChangeForm="(e)=>{specialChangeForm(key, e)}">
        </dynamic-form-item>
      </div>
      <el-form-item v-if="$slots.operations" class="operations" :label-width="labelWidth">
        <slot name="operations"></slot>
      </el-form-item>
    </el-form>
  </div>
</template>

<script>
import DynamicFormItem from "../dynamic-form-item/form-item";
import { isComplexType, getLabelWidth, findTypeDescriptor } from "../utils";
import i18n from "../i18n";
export default {
  name: "dynamic-form",
  props: {
    tips: {
      type: Object,
    },
    value: {
      type: Object,
      required: true,
    },
    lang: {
      type: String,
      default: "zh_CN",
    },
    /**
     *
     */
    languages: Object,
    /**
     *
     */
    descriptors: {
      type: Object,
      required: true,
    },
    /**
     * size of the input component
     */
    size: {
      type: String,
      default: "small",
    },
    /**
     * background-color of form
     */
    backgroundColor: {
      type: String,
      default: "#FFFFFF",
    },
    /**
     * font-size of form
     */
    fontSize: {
      type: Number,
      default: 14,
    },
    /**
     * darken sub-form's background-color with offset while get positive integer
     */
    bgColorOffset: {
      type: Number,
      default: 8,
    },
  },
  components: {
    DynamicFormItem,
  },
  computed: {
    _value: {
      get() {
        return this.value;
      },
      set(value) {
        this.$emit("input", value);
      },
    },
    labelWidth() {
      return getLabelWidth(this.descriptors, this.fontSize);
    },
    style() {
      const style = {
        fontSize: `${this.fontSize}px`,
        backgroundColor: this.backgroundColor,
      };
      return style;
    },
    language() {
      return (this.languages || i18n)[this.lang];
    },
  },
  data() {
    return {
      i18n,
      fileData: '',
      iTime: null
    };
  },
  created() {
    this.init();
    let token = sessionStorage.getItem("token");
    this.Authorization = {
      Authorization: "bearer " + token,
    };
  },
  methods: {
    findTypeDescriptor,
    init() {
      this.initValue();
      // console.log(this.descriptors)
    },
    initValue() {
      for (const key in this.descriptors) {
        if(this.descriptors[key].defaultValue){
           this.$set(this._value, key, this.descriptors[key].defaultValue);
        }
        this.setValueKey(this, this._value, key, this.descriptors[key]);
      }
    },
    setValueKey(target, value, key, descriptor) {
      if (isComplexType(descriptor.type)) {
        if (descriptor.type === "object") {
          // object
          if (descriptor.fields) {
            // normal object
            if (value[key] === undefined) {
              target.$set(value, key, {});
            }
            for (const _key in descriptor.fields) {
              target.setValueKey(
                target,
                value[key],
                _key,
                descriptor.fields[_key]
              );
            }
          } else {
            // hashmap
            if (value[key] === undefined) {
              target.$set(value, key, {});
            }
          }
        } else {
          // array
          if (value[key] === undefined) {
            target.$set(value, key, []);
          }
        }
      } else {
        if (value[key] === undefined) {
          target.$set(value, key, null);
        }
      }
    },
    validate(func) {
      if (typeof func === "function") {
        this.$refs["dynamic-form"].validate((valid) => {
          func(valid);
        });
      } else {
        return new Promise((resolve, reject) => {
          this.$refs["dynamic-form"].validate((valid) => {
            resolve(valid);
          });
        });
      }
    },

    resetFields() {
      this.$refs["dynamic-form"].resetFields();
    },
    clearValidate() {
      this.$refs["dynamic-form"].clearValidate();
    },

    // onChangePreview(file, fileList) {
    //   this.$emit("listenChild", file, fileList);
    //   console.log(file, fileList)
    // },

    /** 多文件上传处理 */
    handleUpload() {
      let self = this;
      this.fileData = new FormData()
      this.$refs.upload[0].submit();

      let fileRun = true;
      let fileList = this.fileData.getAll('file');
      fileList.forEach(item => {
        if (/.*[,].*/.test(item.name)) {
          fileRun = false;
        }
      });
      if (!fileRun) {
        this.$message.error('请注意：文件名称不要使用英文逗号，请在上传列表中删除，修改名称后重新上传。');
        return;
      }

      let config = {
        headers: {
          'Content-Type': 'multipart/form-data'
        }
      }
      self.$postUpload(self.baseURL + self.site.multiUpload, self.fileData, config).then((res) => {
        this.$emit("listenChild", res);
      });
    },
    uploadFile(file) {
      this.fileData.append('file', file.file);
    },
    handleUploadChang(file) {
      clearTimeout(this.iTime);
      this.iTime = setTimeout(this.handleUpload, 500);
    },
    handleUploadRemove(file, fileList) {
      this.handleUpload();
    },
    /**
     * 特殊的改变控制，3层
     * 2022-06-26
     */
    specialChangeForm(key, e) {
      // console.log(` specialChangeForm .... `, key, e);
      this.$emit(`specialChange`, key, e);
    }, // specialChangeForm
  },
};
</script>

<style lang="scss" scoped>
</style>
