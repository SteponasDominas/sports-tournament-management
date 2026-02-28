package lt.vu.mybatis.dao;

import lt.vu.mybatis.model.TournamentMyBatis;
import org.mybatis.cdi.Mapper;

import java.util.List;

@Mapper
public interface TournamentMapper {
    int insert(TournamentMyBatis record);

    int updateByPrimaryKey(TournamentMyBatis record);

    List<TournamentMyBatis> selectAll();

    TournamentMyBatis selectByTitle(String title);
}
