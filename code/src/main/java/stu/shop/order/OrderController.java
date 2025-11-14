package stu.shop.order;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.apache.log4j.Logger;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

import stu.common.common.CommandMap;
import stu.shop.basket.BasketService;

@Controller
public class OrderController {
	
	Logger log = Logger.getLogger(this.getClass()); //로그
	/*
	 * @Resource(name="orderService") private OrderService orderService;
	 */
	@Resource(name="basketService")
	private BasketService basketService;
	
	@Resource(name="orderService")
	private OrderService orderService;
	
	
	//장바구니 모두구매
	@RequestMapping(value="/order/basketAllOrderWrite.do")
	public ModelAndView basketAllOrderSelect(CommandMap commandMap, HttpServletRequest request) throws Exception {
		
		ModelAndView mv = new ModelAndView("order/orderWrite");
		Object MEMBER_NO = ""; //세션값 가져오기 
		HttpSession session = request.getSession(); 
		MEMBER_NO = (Object)session.getAttribute("SESSION_NO"); 
		commandMap.remove("MEMBER_NO"); // 기존 회원번호 데이터 삭제 
		commandMap.put("MEMBER_NO", MEMBER_NO); // 세션 값으로 적용
		List<Map<String,Object>> list = basketService.basketList(commandMap);
		Map<String,Object> map = orderService.orderMemberInfo(commandMap, request);
		List<Map<String,Object>> list2 = orderService.memberCoupon(commandMap);
		mv.addObject("list", list);
		mv.addObject("list2", list2);
		mv.addObject("map", map);
		System.out.println(list);
		System.out.println(map);
		System.out.println(list2);
		return mv;
	}
	
	//장바구니 선택상품 구매
	@RequestMapping(value="/order/basketSelectOrder.do")
	public ModelAndView basketSelect(CommandMap commandMap, HttpServletRequest request) throws Exception {
		
		ModelAndView mv = new ModelAndView("order/orderWrite");
		Object MEMBER_NO = ""; //세션값 가져오기 
		HttpSession session = request.getSession(); 
		MEMBER_NO = (Object)session.getAttribute("SESSION_NO"); 
		commandMap.remove("MEMBER_NO"); // 기존 회원번호 데이터 삭제 
		commandMap.put("MEMBER_NO", MEMBER_NO); // 세션 값으로 적용
		List<Map<String,Object>> list = basketService.basketSelectList(commandMap, request); //선택한 장바구니번호의 상품 
		Map<String,Object> map = orderService.orderMemberInfo(commandMap, request); //주문자정보
		List<Map<String,Object>> list2 = orderService.memberCoupon(commandMap); //주문자 쿠폰내역
		mv.addObject("list", list);
		mv.addObject("map", map);
		mv.addObject("list2", list2);
		System.out.println(list);
		System.out.println(map);
		System.out.println(list2);
		return mv;
	}
	
	//수정된 상품 결제 코드
	@RequestMapping(value="/order/orderPay.do")
	public ModelAndView orderPay(CommandMap commandMap, HttpServletRequest request) throws Exception {
	    
	    HttpSession session = request.getSession(); 
	    Object MEMBER_NO = (Object)session.getAttribute("SESSION_NO"); 
	    commandMap.put("MEMBER_NO", MEMBER_NO); 
	    
	    // 1. 주문 상태를 '결제 대기'로 설정
	    commandMap.put("ORDER_STATUS", "PENDING"); // '결제대기' 상태값
	    
	    // 2. '결제 대기' 상태로 DB에 주문서(Order) 생성
	    //    (이때 <selectKey>가 commandMap에 'ORDER_NO'를 넣어줍니다)
	    orderService.insertOrder(commandMap, request); 
	    
	    // 3. [!!수정!!] selectOrder() 호출 삭제
	    // Map<String,Object> map = orderService.selectOrder(commandMap, request); // <-- 이 줄을 삭제합니다.
	    
	    // 4. 방금 생성된 '결제 대기' 주문 정보를 '가짜 결제 페이지'로 넘김
	    ModelAndView mv = new ModelAndView("order/paymentGatewaySimulator");
	    
	    // [!!수정!!] 'map' 대신 commandMap.getMap()을 'orderInfo'로 전달합니다.
	    // (commandMap에는 폼에서 전송된 ORDER_TOTAL_PAY_PRICE와
	    //  <selectKey>가 넣어준 ORDER_NO가 모두 들어있습니다.)
	    mv.addObject("orderInfo", commandMap.getMap()); 
	    return mv;
	}
	
	//추가된 코드(가상 결제창 - 결제 대기를 만들기 위해 수정된 코드
	// 2. 결제 완료 처리 (!!취약한 로직!!)
	@RequestMapping(value="/order/paymentComplete.do")
	public ModelAndView paymentComplete(CommandMap commandMap, HttpServletRequest request) throws Exception {

	    // 1. 세션에서 회원번호 가져오기 (updateMember에 필요)
	    HttpSession session = request.getSession(); 
	    Object MEMBER_NO = (Object)session.getAttribute("SESSION_NO"); 
	    commandMap.put("MEMBER_NO", MEMBER_NO); 

	    // 2. (가상) 결제 성공 -> 주문 상태 'PAID'로 변경
	    //    (commandMap에 URL로 넘어온 ORDER_NO가 들어있음)
	    commandMap.put("ORDER_STATUS", "PAID");
	    orderService.updateOrderStatus(commandMap); 

	    // [!! 3. 중요!!] 
	    // updateMember를 호출하기 *전에* DB에서 방금 결제된 주문 정보를 가져와야 합니다.
	    // (이때 orderInfo 맵에는 ORDER_NO와 ORDER_TOTAL_PAY_PRICE 등이 들어있어야 함)
	    Map<String,Object> orderInfo = orderService.selectOrder(commandMap, request);
	    
	    // [!! 4. 중요!!] 
	    // updateMember가 필요로 하는 '결제 금액'을 commandMap에 추가합니다.
	    commandMap.put("ORDER_TOTAL_ORDER_PRICE", orderInfo.get("ORDER_TOTAL_PAY_PRICE"));

	    // 5. 회원 정보 업데이트 (총 구매액, 등급 등)
	    orderService.updateMember(commandMap, request);

	    // 6. 최종 '주문 완료' 페이지로 보냄
	    //    (orderFinish.jsp는 ${map.ORDER_NO}를 사용하므로
	    //     방금 조회한 orderInfo 맵을 "map"이라는 이름으로 전달)
	    ModelAndView mv = new ModelAndView("order/orderFinish");
	    mv.addObject("map", orderInfo); 
	    return mv;
	}

	//주문자 정보변경
	@RequestMapping(value="/order/orderModify.do")
	public ModelAndView orderModify(CommandMap commandMap, HttpServletRequest request) throws Exception {
		System.out.println(commandMap.get("ORDER_NO"));
			
		ModelAndView mv = new ModelAndView("redirect:/my_detail.do");
		mv.addObject("order_no", commandMap.get("ORDER_NO"));
		//수량수정
		orderService.orderModify(commandMap, request);
		return mv;
	}
}
