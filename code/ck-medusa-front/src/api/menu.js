import API from '../common/apiutils';

export const getValidMenuList = API.createFetchJson({
  url: '/menu/menu/validList',
  method: API.METHODS.GET,
});

export const getAllMenuList = API.createFetchJson({
  url: '/menu/menu/list',
  method: API.METHODS.GET,
});
