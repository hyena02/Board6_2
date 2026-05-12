package com.green.paging.controller;


import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;


import com.green.board.dto.BoardDto;
import com.green.board.mapper.BoardMapper;
import com.green.config.WebMvcConfig;
import com.green.interceptor.AuthInterceptor;
import com.green.menus.dto.MenuDTO;
import com.green.menus.mapper.MenuMapper;
import com.green.paging.dto.Pagination;
import com.green.paging.dto.SearchDto;
import com.green.paging.mapper.BoardPagingMapper;

@Controller
@RequestMapping("/BoardPaging")
public class BoardPagingController {

    private final WebMvcConfig webMvcConfig;

    private final AuthInterceptor authInterceptor;
	
	@Autowired
	private MenuMapper menuMapper;
	
	@Autowired
	private BoardPagingMapper boardPagingMapper;

    BoardPagingController(AuthInterceptor authInterceptor, WebMvcConfig webMvcConfig) {
        this.authInterceptor = authInterceptor;
        this.webMvcConfig = webMvcConfig;
    }

	//BoardPaging/List?menu_id=MENU01&nowpage=1
	@RequestMapping("/List")
	public ModelAndView list(BoardDto boardDto, int nowpage
			,String searchType, String keyword) { 
	
		// 메뉴목록 : menus.jsp 용
		List<MenuDTO> menuList = menuMapper.getMenuList();
		
		//게시물 목록 조회(페이징해서)
		// 해당 메뉴의 자료갯수 : 
		int totalCount 
				= boardPagingMapper.count(boardDto, searchType, keyword); // menu_id
		System.out.println("totalCount:" + totalCount);
		
		// 페이징을 위한 초기설정
  		SearchDto	searchDto = new SearchDto();
  		
		searchDto.setPageNo(nowpage);			// 현재 페이지 정보
		searchDto.setNumOfRows(10);				// 한 페이지에 출력할 페이지 수 
		searchDto.setPageSize(10);				// paging.jsp 에 한줄에 출력될 페이지 번호 수 : 처음 이전 1 2 3 ... 10 다음 마지막 

		// Pagination 설정
		Pagination pagination = new Pagination(totalCount, searchDto);
		searchDto.setPagination(pagination);
		
		// 검색 조건 추가
		// 추가된 검색조건
		
		String menu_id  = boardDto.getMenu_id();
		
		int offset 		= searchDto.getOffset();
		int numOfRows 	= searchDto.getNumOfRows();
		
		List<BoardDto> list = boardPagingMapper.getBoardPagingList(menu_id, searchType, keyword, offset, numOfRows );
	
		
		ModelAndView mv = new ModelAndView();
		
		mv.setViewName("boardpaging/list");		//jsp
		mv.addObject("menuList", menuList);
		
		mv.addObject("nowpage", nowpage);
		mv.addObject("menu_id",menu_id);		// 현재 메뉴정보
		
		mv.addObject("bList", list);
		mv.addObject("searchDto", searchDto);
		
		mv.addObject("searchType", searchType);
		mv.addObject("keyword", keyword);
		
		return mv;
	}//Mav list

	//BoardPaging/View?idx=107&menu_id=MENU01&nowpage=1
	@RequestMapping("/View")
	public ModelAndView view(BoardDto boardDto, int nowpage) {
		//메뉴목록 조회
		List<MenuDTO> menuList = menuMapper.getMenuList();
		
		//idx 로 게시글 한개를 조회
		BoardDto board = BoardPagingMapper.getBoard(boardDto);
		
		String menu_id = board.getMenu_id();
		
		ModelAndView mv = new ModelAndView();
		mv.setViewName("boardpaging/view");
		mv.addObject("menuList", menuList);
		
		mv.addObject("menu_id",menu_id);
		mv.addObject("nowpage",nowpage);
		
		mv.addObject("board",board);
		
		
		
		return null;
	}
	
	//BoardPaging/WriteForm?menu_id=MENU01&nowpage=1
	
	
}
