import React from "react";
import PropTypes from "prop-types";
import _ from "lodash";
import {Icon, Modal, Row, Col, Tree, Input, Checkbox, Tag, Pagination} from "antd";
const Search = Input.Search;

const DEFAULT_LIMIT = 10;
const DEFAULT_PAGE_INDEX = 1;
const ROLE_VALID_STATU = 1;
const PAGE_SIZE_OPTIONS = ['5', '10', '20', '40'];
const DEFAULT_FILTER = {
  pageIndex: DEFAULT_PAGE_INDEX,
  limit: DEFAULT_LIMIT,
  statusEq: ROLE_VALID_STATU,
};

export default class UserRelateRoleModal extends React.Component {
  static propTypes = {
    onRoleListSearch: PropTypes.func.required,
    onUserRelateRoleChange: PropTypes.func.required,
    onRoleListFilterChange: PropTypes.func.required
  };

  state = {
    selectedList: {
      dataList: []
    },
    selectedRoles: []
  };

  componentWillMount() {
    this.props.onRoleListSearch({...this.props.user.role.list.filter, statusEq: 1});
  }

  componentWillReceiveProps(nextProps) {
    if (this.props.user.role.selectedList !== nextProps.user.role.selectedList) {
      let selectedRoles = [];
      for (let i of nextProps.user.role.selectedList.dataList) {
        selectedRoles.push(i.roleId);
      }
      this.setState({selectedRoles});
      this.setState({selectedList: nextProps.user.role.selectedList});
    }
  }

  onOk = () => {
    this.props.onRoleListFilterChange(DEFAULT_FILTER);
    this.props.onUserRelateRoleChange({visible: false});
    this.props.onUserBindRolesChange({
      userId: this.props.user.role.key.userId,
      roleIds: this.state.selectedRoles
    });
  };

  onCancel = () => {
    this.props.onRoleListFilterChange(DEFAULT_FILTER);
    this.props.onUserRelateRoleChange({visible: false});
  };

  // 查询过滤条件变化
  onChange = (e) => {
    this.props.onRoleListFilterChange({
      ...this.props.user.role.list.filter,
      nameLike: e.target.value
    });
  };

  /**
   * 搜索角色列表
   */
  onSearch = (value) => {
    const filter = {
      ...DEFAULT_FILTER,
      nameLike: this.props.user.role.list.filter.nameLike
    };
    this.props.onRoleListFilterChange(filter);
    this.props.onRoleListSearch({...filter, statusEq: 1});
  };

  /**
   * 页数或页码变化
   */
  onPageChange = (pageIndex, limit) => {
    this.props.onRoleListFilterChange({...this.props.user.role.list.filter, pageIndex, limit});
    this.props.onRoleListSearch({...this.props.user.role.list.filter, pageIndex, limit, statusEq: 1});
  };

  onChangeCheckbox = (e, item, index) => {
    console.log('onChangeCheckbox e', e);
    console.log('onChangeCheckbox item', item);
    const dataList = this.state.selectedList.dataList;
    if (e.target.checked) {
      this.setState({
        selectedList: {
          ...this.state.selectedList,
          dataList: [...dataList, item]
        },
        selectedRoles: [...this.state.selectedRoles, item.roleId]
      });
    } else {
      this.setState({
        selectedList: {
          ...this.state.selectedList,
          dataList: dataList.filter(i => i.roleId !== item.roleId)
        },
        selectedRoles: this.state.selectedRoles.filter(i => i !== item.roleId)
      });
    }
  };

  onCloseTag = (item) => {
    const dataList = this.state.selectedList.dataList;
    this.setState({
      selectedList: {
        ...this.state.selectedList,
        dataList: dataList.filter(i => i.roleId !== item.roleId)
      },
      selectedRoles: this.state.selectedRoles.filter(i => i !== item.roleId)
    });
  };

  render() {
    const {role} = this.props.user;

    const isItemChecked = (item, selectedItems) => {
      if (_.isNil(selectedItems)) {
        return null;
      }
      return !!_.find(selectedItems.dataList, {roleId: item.roleId});
    };

    // 根据角色列表数据和当前用户绑定的角色信息渲染 checkbox 组
    const getCheckboxesComp = (result, selectedList) => {
      if (_.isNil(result.dataList)) {
        return (<h5>没有数据</h5>);
      }
      // prop 内容框 checkboxes
      const itemsCheckboxes = result.dataList.map((item) => {
        let checked = false;
        for (let node of selectedList.dataList) {
          if (_.toString(node.roleId) === _.toString(item.roleId)) {
            checked = true;
            break;
          }
        }
        return (
          <Col span="6" key={ `checkbox-${item.roleId}` }>
            <Checkbox
              checked={ checked }
              onChange={(e) => this.onChangeCheckbox(e, item)}
            >
              { item.name }
            </Checkbox>
          </Col>
        );
      });
      return (
        <Row type="flex" gutter={8}>
          { itemsCheckboxes }
        </Row>
      );
    };

    // 分页组件
    const getPaginationComp = (filter, result) => {
      // console.log('getPaginationComp filter', filter);
      // console.log('getPaginationComp result', result);
      return (
        <div style={{float: 'right'}}>
          <Pagination
            size="small"
            pageSizeOptions={PAGE_SIZE_OPTIONS}
            showSizeChanger
            showQuickJumper
            pageSize={_.isNil(filter) ? DEFAULT_LIMIT : filter.limit}
            total={result.totalCount}
            current={_.isNil(result.currentPage) ? DEFAULT_PAGE_INDEX : result.currentPage}
            onChange={this.onPageChange}
            onShowSizeChange={this.onPageChange}
          />
        </div>
      );
    };

    // 标签组件
    const getTagsComp = (selectedList) => {
      const total = _.isEmpty(selectedList.dataList) ? 0 : selectedList.dataList.length;
      const selectedItemTags = selectedList.dataList.map((item) => {
        return (
          <Tag
            key={item.roleId}
            closable color="#108ee9"
            afterClose={() => this.onCloseTag(item)}
          >
            {item.name}
          </Tag>
        );
      });
      return (
        <Row>
          <Col>
            <h5>
              已选择 {total} 项：
            </h5>
            <br />
            {selectedItemTags}
          </Col>
        </Row>
      );
    };

    return (
      <Modal
        title={<span><Icon type="link"/>{` 绑定 ${role.key.name}（登录名：${role.key.loginname}） 的角色`}</span>}
        visible={ role.key.visible }
        width={620}
        maskClosable={false}
        onOk={this.onOk}
        onCancel={this.onCancel}
      >
        <div>
          <Search
            placeholder="请输入角色名或ID"
            style={{width: '50%'}}
            onChange={ this.onChange }
            onSearch={ this.onSearch }
          />
          <br />
          <br />
          {getCheckboxesComp(role.list.result, this.state.selectedList)}
          <br />
          {getPaginationComp(role.list.filter, role.list.result)}
          <br />
          {getTagsComp(this.state.selectedList)}
        </div>
      </Modal>
    );
  }
}
