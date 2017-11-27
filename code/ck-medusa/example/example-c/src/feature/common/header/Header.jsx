import React from 'react';
import { Icon, Menu } from 'antd';

import authThings from '../../general/login/authImportExample';
import './Header.less';

const SubMenu = Menu.SubMenu;

const pmsUtils = authThings.pmsUtils;
const { User } = authThings.pmsModules;

export default class Header extends React.Component {

  handleClick = ({ key }) => {
    switch (key) {
      case 'logout':
        authThings.logoutHandler();
        break;
      case 'login':
        authThings.loginHandler();
        break;
      default:
    }
  };

  render() {
    return (
      <div className="ant-layout-header">
        <div className="header-navbar">
          <Menu className="header-menu" onClick={this.handleClick} mode="horizontal">
            {!pmsUtils.isLogin() ? null :
              (<SubMenu key="user" title={<span><Icon type="user" /><User /></span>}>
                <Menu.Item key="setting:1">选项1</Menu.Item>
                <Menu.Item key="setting:2">选项2</Menu.Item>
                <Menu.Divider />
                <Menu.Item key="logout">注销</Menu.Item>
              </SubMenu>)
            }
            {pmsUtils.isLogin() ? null :
              (<Menu.Item key="login">
                <Icon type="user" />登录
              </Menu.Item>)
            }
            <Menu.Item key="mail">
              <Icon type="question" />帮助
            </Menu.Item>
          </Menu>
        </div>
      </div>
    );
  }
}
