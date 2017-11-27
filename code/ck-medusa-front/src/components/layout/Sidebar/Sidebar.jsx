/**
 * @file 侧边导航栏组件
 * @author Zhang Peng
 * @see https://ant.design/components/layout-cn/
 */
import { Icon, Layout, Menu } from "antd";
import PropTypes from "prop-types";
import React from "react";
import { connect } from "react-redux";
import { matchPath, withRouter } from "react-router";
import { Link } from "react-router";
import { bindActionCreators } from "redux";
import "./Sidebar.less";
import logoImg from "./antd.svg";
import { onMenuValidListSearch, onMenuNavpathChange } from "../../../features/menu/redux/actions";

const {Sider} = Layout;

/**
 * 侧边导航栏组件。侧边栏采用的响应式布局方式，页面大小收缩到一定程度，侧边栏会隐藏。
 * @class
 */
class CustomSidebar extends React.PureComponent {
  static propTypes = {
    validList: PropTypes.array
  };
  static defaultProps = {
    validList: []
  };

  state = {
    openKey: "sub0",
    activeKey: "menu0",
    mode: 'inline',
  };

  componentDidMount() {
    this.props.getAllMenu()
  }

  componentWillReceiveProps(nextProps) {
    Array.isArray(nextProps.items) && nextProps.items.map((item, i) => {
      Array.isArray(item.children) && item.children.map((node) => {
        if (node.url) {
          console.log('menu node', node);
          console.log('menu item', item);
          this.menuClickHandle({
            key: 'menu' + node.key,
            keyPath: ['menu' + node.key, 'sub' + item.key]
          })
        }
      })
    });
  }

  menuClickHandle = (item) => {
    this.setState({
      activeKey: item.key
    });

    console.log('item', item);
    this.props.updateNavPath(item.keyPath, item.key)
  };

  render() {
    const {validList, history} = this.props;
    let {activeKey, openKey} = this.state;

    const _menuProcess = (nodes, pkey) => {
      return Array.isArray(nodes) && nodes.map((item, i) => {
          const menu = _menuProcess(item.children, item.key);
          if (item.url) {
            activeKey = 'menu' + item.key;
            openKey = 'sub' + pkey
          }

          /* 0：Item（默认选择）、1：SubMenu、2：ItemGroup、3：Divider */
          switch (item.type) {
            case 1:
              return (
                <Menu.SubMenu
                  key={item.key}
                  title={<span><Icon type={item.icon}/><span className="nav-text">{item.title}</span></span>}
                >
                  {menu}
                </Menu.SubMenu>
              );
            case 2:
              return (
                <Menu.ItemGroup
                  key={item.key}
                  title={<span><Icon type={item.icon}/><span className="nav-text">{item.title}</span></span>}
                >
                  {menu}
                </Menu.ItemGroup>
              );
            case 3:
              return (
                <Menu.Divider key={item.key}/>
              );
            default:
              return (
                <Menu.Item className="ant-menu-item" key={item.key}>
                  {
                    item.url ? <Link to={item.url}>{item.icon && <Icon type={item.icon}/>}{item.title}</Link> :
                      <span>{item.icon && <Icon type={item.icon}/>}{item.title}</span>
                  }
                </Menu.Item>
              );
              break;
          }
        });
    };

    const menu = _menuProcess(validList);

    return (
      /**
       * 响应式布局
       * 说明：配置 breakpoint 属性即生效，视窗宽度小于 breakpoint 时 Sider 缩小为 collapsedWidth 宽度，
       * 若将 collapsedWidth 设置为零，会出现特殊 trigger。
       */
      <Sider className="ant-layout-sider"
             breakpoint="lg"
             collapsedWidth="0"
      >
        <div className="ant-layout-logo">
          <div className="logo-container">
            <img src={logoImg}/>
            <span>Ant Design</span>
          </div>
        </div>
        <Menu className="ant-menu"
              mode={this.state.mode} theme="dark"
              selectedKeys={[activeKey]}
              defaultOpenKeys={[openKey]}
              onClick={this.menuClickHandle}
        >
          {menu}
          {/*<Menu.Item key="/pages/user">
            <Link to='/pages/user'>用户列表</Link>
          </Menu.Item>
          <Menu.Item key="/pages/role">
            <Link to='/pages/role'>角色列表</Link>
          </Menu.Item>
          <Menu.Item key="/pages/perm">
            <Link to='/pages/perm'>权限列表</Link>
          </Menu.Item>
          <Menu.Item key="/pages/menu">
            <Link to='/pages/menu'>菜单列表</Link>
          </Menu.Item>
          <Menu.Item key="/pages/cache">
            <Link to='/pages/cache'>菜单列表</Link>
          </Menu.Item>*/}
        </Menu>
      </Sider>
    )
  }
}

function mapStateToProps(state) {
  return {
    validList: state.menu.validList
  }
}

function mapDispatchToProps(dispatch) {
  return {
    getAllMenu: bindActionCreators(onMenuValidListSearch, dispatch),
    updateNavPath: bindActionCreators(onMenuNavpathChange, dispatch)
  }
}

export default withRouter(connect(mapStateToProps, mapDispatchToProps)(CustomSidebar))
