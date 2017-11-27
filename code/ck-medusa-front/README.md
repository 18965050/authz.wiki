# medusa-front
XYZ 管理中心认证体系前端应用

## Environment

环境需求：

```
node >= 8
yarn >=1.2
npm(yarn) registry 为公司内部 registry（http://192.168.51.44），有私有库依赖
```

### 公司内部 registry 配置

公司内部 registry 地址为 http://192.168.51.44/   
可通过如下命令配置 npm：
```
yarn set registry http://192.168.51.44
```

**注意：** 公司内部 registry 不使用代理访问，如果配置了代理，通过以下命令去掉：
```
yarn config delete proxy
```

## 组件 view 实现设计规范参考

包含：

 * 容器规范
 * 基本页面布局
 * 页面栅格
 * 横向空间的摆放和间距定义
 * 垂直空间的间距定义
 * 行高间距/段间距规范
 * 字号选用范围
 * 常用色板
 * 光标状态规范
 * 注意事项
 
 具体见图片： [desin-ref.png](design-ref.png)


## Code Style

我们的代遵循统一的代码风格，其内容在参考 [airbnb](https://github.com/airbnb/javascript) 的基础上做了一些修改。

JavaScript (ES6) : [https://github.com/airbnb/javascript](https://github.com/airbnb/javascript)  
React : [https://github.com/airbnb/javascript/tree/master/react](https://github.com/airbnb/javascript/tree/master/react)

修改的内容如下：

#### JavaScript 

* 7.9 默认参数放在最后一位，但是框架要求的原有写法不改变（如 reducer 的 state 必须穿默认值，且是第一个参数。这是可以的）  
* 8.2 如果一个函数适合用一行写出并且只有一个参数，那就把花括号、圆括号和 return 都省略掉。如果不是，那就不要省略。这条是推荐规则，但是并不强制。（warn，not error)  
* 10.6 模块里只有一个 export，用不用 default export 都可以。根据需要来。主要是有些模块虽然暂时一个，但以后有增加的可能性，如果必须用 default export，则各 import 地方也需要修改。
* 15.3 一般推荐使用简写，但是如 `if (collection.length)`  类似，对于非“专业人士”不一定很直观的，可以使用非简写 `if (collection.length > 0)` 的方式  
* 15.5 `case` 与 `default` 中的声明（`let`,`const`,`function`,`class` ）允许不用大括号包裹，需要自己保证在 switch 作用域中声明不重复。
（这条由于 Intellij 格式化问题而定，后面如果解决则使用官方推荐）  
* 18.12 行最大长度定义为 120  
* 22.3 一般，只在类或实例化（new 后）使用帕斯卡方式（首字母大写……），其他一律驼峰。但一些特殊的库（内置 Number 及其他外部如 Immutable.Map）除外。
排除的特殊情况需提出，并在 eslint capIsNewExceptions 中配置。
* no-unused-vars： 未使用的变量改 “error”为 “warn”，主要考虑到开发阶段一些临时定义，但分阶段完成。在功能完成后应修复警告。
* no-use-before-define： 定义前不可被使用关闭 functions 的检查，因为 function 的定义和内容都会被“提升”，是安全的。
为了方便组织代码（如私有方法统一放在最后），准许延后定义 function。


#### React

* Class vs React.createClass vs stateless ： 只使用 `class extends React.Component` 形式创建 React 组件  
* Component Naming：组件为单独文件，不以 "index.jsx" 命名（根组件同样如此）。除非以包为模块单位，并统一 export 较多组件的情况，可酌情添加 "index" 以跟组件方式
引入，否则组件单独文件单独引入。包名（目录名）统一小写，不以 React 组件的帕斯卡方式命名，也不用驼峰，尽量只用一个单词表示。
* How to define propTypes, defaultProps, contextTypes：React 组件的静态属性（propTypes, defaultProps等），方法，等统一写在 React Class 内部。

## ESLint

为了保证 Code Style 的执行，我们使用 ESLint 帮助我们检查不符合规范的地方。其配置文件为 [.eslintrc](..eslintrc) 。  
该工具在常用的编辑器中都有插件支持。我们主要讲 Intellij/WebStorm 中的配置方法。

#### Intellij/WebStorm

1. 打开设置：Settings > Languages & Frameworks > Code Quality Tools > ESLint 
2. 勾选 `Enable` 
3. Configuration file 选择项目根目录下的 ".eslintrc" 

## 目录结构

...to be add

## Develop

（注意：项目依赖于私有包，必须使用公司内部仓库，参见文档的 [公司内部 registry 配置](#公司内部-registry-配置)）

### 安装：

```bash
yarn install
```

### 本地调试运行：

```bash
yarn run start
```

IDE 中可以配置 `run config`,   
如在 Intellij 中添加 npm 类型的 run config，commend 配置为 start，运行即可。

### 访问

运行成功后默认访问 http://127.0.0.1:9000 即可见到效果。  
> 端口号在 ck-medusa-front/config/webpack.config.dev.js 文件的 devServer 中修改。

## Build

生产环境使用 build 后的生成文件，命令如下：

```
yarn run build
```

## 技术栈

* [React](https://github.com/facebook/react)
* [Redux](https://github.com/rackt/redux)
  * react-redux
  * redux-devtools
  * redux-thunk
  * redux-thunk middleware
* [Reselect](https://github.com/reactjs/reselect)
* [react-router](https://github.com/rackt/react-router)
* [react-router-redux](https://github.com/rackt/react-router-redux)
* fetch/[reqwest](https://github.com/ded/reqwest)
* [Lodash](https://lodash.com/docs/)
* [Immutable](https://facebook.github.io/immutable-js/docs/)
* [JSX Control Statements](https://github.com/AlexGilleran/jsx-control-statements)
* [Webpack](https://github.com/webpack/webpack)
  * Bundle splitting and CSS extraction
* [Babel](https://github.com/babel/babel)
  * [react-transform-hmr](https://github.com/gaearon/react-transform-hmr) hot reloading for React components
  * [redbox-react](https://github.com/KeywordBrain/redbox-react) visible error reporting for React components
  * [babel-plugin-transform-runtime](https://www.npmjs.com/package/babel-plugin-transform-runtime) so transforms aren't inlined
  * [babel-plugin-transform-react-constant-elements](https://babeljs.io/docs/plugins/transform-react-constant-elements/) save some memory allocation
  * [babel-plugin-transform-react-remove-prop-types](https://github.com/oliviertassinari/babel-plugin-transform-react-remove-prop-types) remove `PropTypes`
* [ESLint](http://eslint.org)
  * Uses [Standard Style](https://github.com/feross/standard) by default, but you're welcome to change this.
……
