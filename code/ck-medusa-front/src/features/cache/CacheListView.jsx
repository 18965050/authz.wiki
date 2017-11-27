import React from 'react';
import { bindActionCreators } from 'redux';
import { connect } from 'react-redux';
import { Row, Col } from 'antd';
import CacheList from './CacheList';
import { onCacheSync } from './redux/actions';
import authHelper from '../../authHelper';

const pmsModules = authHelper.pmsModules;
const hasPermissionHOC = pmsModules.hasPermissionHOC;

class CacheListView extends React.Component {

  static propTypes = {};
  static defaultProps = {};

  render() {
    return (
      <Row type="flex" justify="center" align="middle">
        <Col span={24}>
          <CacheList {...this.props} />
        </Col>
      </Row>
    );
  }
}

function mapStateToProps(state) {
  return {
    cache: state.cache,
  }
}
function mapDispatchToProps(dispatch) {
  return {
    onCacheSync: bindActionCreators(onCacheSync, dispatch),
  }
}
CacheListView = connect(mapStateToProps, mapDispatchToProps)(CacheListView);
export default hasPermissionHOC('auth:admin:debug')(CacheListView);
