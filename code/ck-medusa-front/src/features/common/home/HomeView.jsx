/**
 * Created by Zhang Peng on 2017/7/21.
 */
import React from 'react';
import { Carousel, Col, Row } from 'antd';
import './HomeView.less';

import img from './timg-3.jpg';

export default class HomeView extends React.Component {
  static propTypes = {};
  static defaultProps = {};

  render() {
    return (
      <Carousel autoplay effect="fade" dots centerMode>
        <Row type="flex" justify="center" align="middle">
          <Col span={24}>
            <h1>HomeView！</h1>
            <h3>建设中，敬请期待...</h3>
            <img alt="建设中..." src={img} />
          </Col>
        </Row>
      </Carousel>
    );
  }
}
