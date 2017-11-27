import React from 'react';
import { Row, Col, Button } from 'antd';
import PropTypes from 'prop-types';

export default class CacheList extends React.Component {

  static propTypes = {
    onCacheSync: PropTypes.func,
  };

  onClick = () => {
    console.log('同步缓存');
    this.props.onCacheSync();
  };

  render() {
    return (
      <Button type="primary" icon="sync" size="large" onClick={this.onClick}>
        刷新缓存
      </Button>
    );
  }
}
