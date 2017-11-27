# 艾欧-管理中心认证模块
## 项目结构
产品模块目前由三个项目构成：

* io-admin-auth-api
* io-admin-auth-basic
* io-admin-auth-compose

basic 项目是基础服务，compose 是依赖于基础服务，并在之上的组合服务。  
而 api 则是这两个服务的 provider 接口集合。

## 依赖原则

项目依赖方面，basic 项目和 compose 项目依赖于 api 项目。其他只存在父级依赖。  
从服务化方面，compose（组合服务）依赖于 basic（基础）服务。产品模块的组合服务也可以依赖于其他模块的基础服务（通过项目依赖 api）。

但是组合服务 **不可** 依赖于其他任意模块的组合服务。基础服务 **不可依赖于任何外部服务** 。
