import React from 'react';
import { bindActionCreators } from 'redux';
import { connect } from 'react-redux';
import { Row, Col } from 'antd';
import MenuList from './MenuList';
import { onMenuListSearch, onMenuDetailKeyChange } from './redux/actions';

import authHelper from '../../authHelper';

const pmsModules = authHelper.pmsModules;
const hasPermissionHOC = pmsModules.hasPermissionHOC;

class MenuListView extends React.Component {

  static propTypes = {};
  static defaultProps = {};

  render() {
    return (
      <Row type="flex" justify="center" align="middle">
        <Col span={24}>
          <MenuList {...this.props} />
        </Col>
      </Row>
    );
  }
}

function mapStateToProps(state) {
  return {
    list: state.menu.list,
    key: state.menu.key
  }
}
function mapDispatchToProps(dispatch) {
  return {
    onMenuListSearch: bindActionCreators(onMenuListSearch, dispatch),
    onMenuDetailKeyChange: bindActionCreators(onMenuDetailKeyChange, dispatch),
  }
}

export default hasPermissionHOC('auth:admin:view')(connect(mapStateToProps, mapDispatchToProps)(MenuListView));
