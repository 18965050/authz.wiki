import React, { PropTypes } from 'react';
import { bindActionCreators } from 'redux';
import { connect } from 'react-redux';
import { Menu, Icon, message } from 'antd';
import { selectMenu } from '../menu/menuActions';

import './SideBar.less';

const SubMenu = Menu.SubMenu;
const MenuItemGroup = Menu.ItemGroup;

class Sidebar extends React.Component {

  static propTypes = {
    currentKey: PropTypes.string.isRequired,
    currentSubMenu: PropTypes.string.isRequired,
    onMenuClicked: PropTypes.func.isRequired,
  };

  constructor(props) {
    super(props);
    this.state = {
      globalPropsRefreshing: false,
    };
  }

  currentKeyArray = (currentKey) => {
    const tempArr = currentKey.split('/');
    const arr = [currentKey];
    for (let i = 0; i < tempArr.length; i += 1) {
      if (i === 0) {
        arr.push(tempArr[i]);
      }
      const temp = tempArr[i].concat('/').concat(tempArr[i + 1]);
      arr.push(temp);
    }
    return arr;
  };

  render() {
    return (
      <aside className="ant-layout-sider">
        <div className="ant-layout-logo" />
        <Menu
          onClick={this.props.onMenuClicked}
          style={{ width: 240 }}
          defaultOpenKeys={[this.props.currentSubMenu]}
          selectedKeys={this.currentKeyArray(this.props.currentKey)}
          mode="inline"
          theme="dark"
        >
          <Menu.Item key="test"><Icon type="appstore" />测试</Menu.Item>
          <Menu.Item key="home"><Icon type="home" />首页</Menu.Item>
        </Menu>
      </aside>
    );
  }
}

function mapStateToProps(state) {
  return {
    currentKey: state.menu.currentKey,
    currentSubMenu: state.menu.currentSubMenu,
  };
}

function mapDispatchToProps(dispatch) {
  return {
    onMenuClicked: bindActionCreators(selectMenu, dispatch),
  };
}

export default connect(mapStateToProps, mapDispatchToProps)(Sidebar);
