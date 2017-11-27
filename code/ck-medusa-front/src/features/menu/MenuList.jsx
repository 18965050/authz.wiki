import React from 'react';
import PropTypes from 'prop-types';
import { Row, Col, Tree, Input, Tag } from 'antd';
import moment from 'moment';
import _ from 'lodash';

const TreeNode = Tree.TreeNode;

export default class MenuList extends React.Component {

  static propTypes = {
    list: PropTypes.array,
    onMenuListSearch: PropTypes.func,
  };

  state = {
    selectedKeys: [],
    list: [],
    allData: [],
    key: {
      visible: false,
      menuId: {},
      detail: {},
    },
  };

  componentWillMount() {
    this.props.onMenuListSearch();
  }

  componentWillReceiveProps(nextProps) {
    if (this.props.list !== nextProps.list) {
      this.setState({
        allData: nextProps.list,
      });
    }
  }

  onSelect = (selectedKeys, info) => {
    if (_.isArray(selectedKeys) && !_.isEmpty(selectedKeys)) {
      const menuId = _.toString(selectedKeys[0]);
      let selectedItem = null;
      const getSelectedItem = (data) => {
        if (_.toString(data.menuId) === _.toString(menuId)) {
          selectedItem = data;
          return;
        } else if (data.children) {
          for (const item of data.children) {
            getSelectedItem(item);
          }
        }
      };

      for (const node of this.state.allData) {
        getSelectedItem(node, menuId);
      }

      if (selectedItem) {
        this.setState({
          key: {
            visible: true,
            menuId: menuId,
            detail: selectedItem,
          },
        });
      }
    }

    this.setState({ selectedKeys });
  };

  render() {
    const loop = data => data.map((item) => {
      if (item.children) {
        return (
          <TreeNode key={item.menuId} title={item.title}>
            {loop(item.children)}
          </TreeNode>
        );
      }
      return <TreeNode key={item.menuId} title={item.title} />;
    });

    let date = _.isNil(this.state.key.detail) ? '' : moment(this.state.key.detail.createTime, 'YYYY-MM-DD HH:mm');
    console.log('date', date);
    return (
      <Row>
        <Col span={12}>
          <h1>菜单列表</h1>
          <br />
          <Tree
            showLine
            selectedKeys={this.state.selectedKeys}
            onSelect={this.onSelect}
          >
            {loop(this.state.allData)}
          </Tree>
        </Col>

        <Col span={12}>
          <div hidden={!this.state.key.visible}>
            <h1>菜单详情</h1>
            <br />
            <Row style={{ fontSize: 14 }}>
              <Col span={8}>
                URL: {_.isNil(this.state.key.detail) ? '' : this.state.key.detail.url}
              </Col>
              <Col span={8}>
                表达式: {_.isNil(this.state.key.detail) ? '' : this.state.key.detail.permsExps}
              </Col>
              <Col span={8}>
                创建时间：{_.isNil(this.state.key.detail) ? '' : moment(this.state.key.detail.createTime).format("YYYY-MM-DD hh:mm:ss")}
              </Col>
            </Row>
            <br />
          </div>
        </Col>

      </Row>
    );
  }
}
