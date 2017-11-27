import React, { PropTypes } from 'react';
import { Modal, Spin, Tree, Input, Icon, Tag, Row, Col } from 'antd';
const Search = Input.Search;
import { toNodeData, filterNodeData, leavesNodeData, toTreeNode } from './redux/relatePerm';
import _ from 'lodash';

export default class RoleRelatePermModal extends React.Component {
  static propTypes = {}
  static propTypes = {}

  state = {
    allData: [],
    filterKey: '',
    findKeys: [],
    expandedKeys: [],
  }

  shouldComponentUpdate(nextProps, nextState) {
    return this.props.perm !== nextProps.perm || this.state !== nextState || this.props.loading !== nextProps.loading;
  }

  componentWillReceiveProps(nextProps) {
    this.setState({
      allData: toNodeData(nextProps.perm.list || []),
      checkedKeys: nextProps.perm.checkedKeys,
    });
  }

  handleOk = () => {
    if (this.props.perm.batch) {
      this.props.onBatchRolePermRelateSubmit({
        roleIds: this.props.result.selects,
        permIds: this.props.perm.checkedKeys
      }, () => {
      });
    } else {
      this.props.onRoleRelatePermSubmit({
        roleId: this.props.perm.roleId,
        permIds: this.props.perm.checkedKeys
      }, () => {
      });
    }
  }

  onExpand = (expandedKeys) => {
    this.setState({
      expandedKeys,
      autoExpandParent: true,
    });
  }

  onFilter = (value) => {
    const findKeys = [];
    if (value.trim().length) {
      const search = data => data.map(item => {
        if (item.key.indexOf(value) > -1 || item.title.replace(/\s+/g, '').indexOf(value) > -1) {
          findKeys.push(item.key);
        }
        if (item.children) {
          search(item.children);
        }
      });
      search(this.state.allData)
    }
    this.setState({
      findKeys,
      filterKey: value,
      expandedKeys: findKeys,
    });
  }

  onCheck = (checkedKeys) => {
    this.props.onRoleRelatePermChange({ checkedKeys: checkedKeys.filter(v => v.startsWith('p:')).map(v => Number(v.split(':')[1])) });
  }

  onTagDelete = (key) => {
    const {onRoleRelatePermChange, perm} = this.props;
    onRoleRelatePermChange({ checkedKeys: perm.checkedKeys.filter(v => v !== key) });
  }

  render() {
    const { perm, onRoleRelatePermChange, loading } = this.props;
    const nodes = toNodeData(perm.list || []);
    const checkedKeys = (perm.checkedKeys || []).map(v => `p:${v}`);
    const filterNodes = filterNodeData(toNodeData(perm.list || []), checkedKeys);
    // 为方便选择，输入过滤条件后只显示已匹配的及已选择的
    let findNodes = null;
    if (this.state.findKeys && this.state.findKeys.length) {
      findNodes = filterNodeData(nodes, [...this.state.findKeys, ...checkedKeys]);
    }
    const leaves = _.flattenDeep(leavesNodeData(filterNodes));

    return (
      <Modal
        title={<span><Icon type="link" />{ ` 绑定到 ${perm.roleName} 的权限`}</span>}
        visible={ perm.visible }
        onOk={this.handleOk}
        width={600}
        maskClosable={false}
        onCancel={() => onRoleRelatePermChange({ visible: false })}
      >
        <Spin spinning={loading}>
          <div>
            <div>
              <Search
                style={{ width: '100%' }}
                placeholder="请输入模块ID或名称、权限ID或名称"
                onChange={e => this.onFilter(e.target.value)}
              />
            </div>
            <div>&nbsp;</div>
            <div style={{ height: 320, overflow: 'auto' }}>
              <Tree
                multiple
                checkable
                onCheck={this.onCheck}
                onExpand={this.onExpand}
                checkedKeys={checkedKeys}
                expandedKeys={this.state.expandedKeys}
                autoExpandParent={!!this.state.filterKey.trim()}
              >
                {toTreeNode(findNodes || nodes, this.state.findKeys)}
              </Tree>
            </div>
            <div>&nbsp;</div>
            <Row type="flex" justify="center">
              <Col span="24">
                <label>已选择 {checkedKeys.length} 个权限：</label>
              </Col>
            </Row>
            <div>&nbsp;</div>
            <Row type="flex" justify="center" style={{ height: 60, overflow: 'auto' }}>
              <Col span="24">
                {leaves.map(item => {
                  if (item && item.key) {
                    return <Tag
                      closable
                      key={ '' + item.key}
                      color="#108ee9"
                      afterClose={ () => this.onTagDelete(Number(item.key.split(':')[1])) }
                    >{item.title}[{(item.key).split(':')[1]}]</Tag>
                  }
                  return null;
                })}
              </Col>
            </Row>
          </div>
        </Spin>
      </Modal>
    );
  }
}
