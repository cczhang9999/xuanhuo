import Svg from './svg';

/* istanbul ignore next */
Svg.install = function(Vue) {
  Vue.component(Svg.name, Svg);
};

export default Svg;
